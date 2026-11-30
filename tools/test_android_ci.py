import importlib.util
from pathlib import Path
import tempfile
import unittest
import zipfile

spec = importlib.util.spec_from_file_location('android_ci', Path(__file__).with_name('android-ci.py'))
ci = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ci)

class Tests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        (self.root / 'app').mkdir()
    def gradle(self, body):
        (self.root / 'app/build.gradle').write_text(body)
    def apk(self, abi=None, lib=True):
        f = self.root / 'app/build/outputs/apk/debug/app-debug.apk'
        f.parent.mkdir(parents=True, exist_ok=True)
        with zipfile.ZipFile(f, 'w') as z:
            z.writestr('AndroidManifest.xml', b'x')
            z.writestr('classes.dex', b'x')
            if lib:
                for a in ([abi] if abi else ['arm64-v8a','armeabi-v7a','x86','x86_64']):
                    z.writestr(f'lib/{a}/libmimir.so', b'x')
    def test_sdk_groovy(self):
        self.gradle('android {\n compileSdk 37\n}')
        self.assertEqual(ci.sdk(self.root, 'auto'), '37')
    def test_sdk_kotlin(self):
        self.gradle('compileSdk = 36')
        self.assertEqual(ci.sdk(self.root, 'auto'), '36')
    def test_sdk_legacy(self):
        self.gradle('compileSdkVersion 35')
        self.assertEqual(ci.sdk(self.root, 'auto'), '35')
    def test_sdk_override(self):
        self.assertEqual(ci.sdk(self.root, '37'), '37')
    def test_sdk_reject_injection(self):
        with self.assertRaises(ValueError): ci.sdk(self.root, '37; ls')
    def test_sdk_missing(self):
        with self.assertRaises(ValueError): ci.sdk(self.root, 'auto')
    def test_sdk_ambiguous(self):
        self.gradle('compileSdk 37\ncompileSdk 36')
        with self.assertRaises(ValueError): ci.sdk(self.root, 'auto')
    def test_apk_good(self):
        self.apk()
        ci.verify(self.root)
    def test_apk_missing_native(self):
        self.apk(lib=False)
        with self.assertRaises(ValueError): ci.verify(self.root)
    def test_apk_missing_arm64(self):
        self.apk(abi='x86_64')
        with self.assertRaises(ValueError): ci.verify(self.root)
    def test_apk_absent(self):
        with self.assertRaises(ValueError): ci.verify(self.root)
if __name__ == '__main__': unittest.main()
