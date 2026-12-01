package com.revertron.mimir.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.revertron.mimir.R
import com.revertron.mimir.createPlaceholderAvatar
import uniffi.mimir.StoredDraft
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ContactsAdapter(
    private var allItems: List<ChatListItem>,
    private val onClick: View.OnClickListener,
    private val onLongClick: View.OnLongClickListener?
) : RecyclerView.Adapter<ContactsAdapter.ViewHolder>() {

    private val timeFormatter = SimpleDateFormat.getTimeInstance(DateFormat.SHORT)
    private val dateFormatter = SimpleDateFormat.getDateInstance(DateFormat.SHORT)
    private var visibleItems: List<ChatListItem> = allItems
    private var query: String = ""

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val contactName: AppCompatTextView = view.findViewById(R.id.contact_name)
        val lastMessage: AppCompatTextView = view.findViewById(R.id.last_message)
        val lastMessageTime: AppCompatTextView = view.findViewById(R.id.last_message_time)
        val unreadCount: AppCompatTextView = view.findViewById(R.id.unread_count)
        val deliveredIcon: AppCompatImageView = view.findViewById(R.id.delivered_icon)
        val avatar: AppCompatImageView = view.findViewById(R.id.avatar)
        val groupChatIcon: AppCompatImageView = view.findViewById(R.id.group_chat_icon)
        val reactionsIndicator: AppCompatImageView = view.findViewById(R.id.reactions_indicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.contact_item, parent, false)
        view.setOnClickListener(onClick)
        onLongClick?.let { view.setOnLongClickListener(it) }
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = visibleItems[position]
        holder.unreadCount.visibility = View.GONE
        holder.reactionsIndicator.visibility = View.GONE
        holder.groupChatIcon.visibility = View.GONE

        holder.contactName.text = item.name.ifEmpty {
            holder.itemView.context.getString(R.string.unknown_nickname)
        }

        if (item.lastMessageTime > 0) {
            holder.lastMessageTime.visibility = View.VISIBLE
            val date = Date(item.lastMessageTime)
            val diff = Date().time - date.time
            holder.lastMessageTime.text = if (diff > 86400 * 1000) dateFormatter.format(date) else timeFormatter.format(date)
        } else {
            holder.lastMessageTime.visibility = View.GONE
        }

        if (item.unreadCount > 0) {
            holder.unreadCount.text = item.unreadCount.toString()
            holder.unreadCount.visibility = View.VISIBLE
            holder.deliveredIcon.visibility = View.GONE
        } else {
            holder.unreadCount.visibility = View.GONE
        }

        holder.reactionsIndicator.visibility = if (item.unseenReactions > 0) View.VISIBLE else View.GONE

        when (item) {
            is ChatListItem.ContactItem -> bindContactItem(holder, item)
            is ChatListItem.GroupChatItem -> bindGroupChatItem(holder, item)
            is ChatListItem.SavedMessagesItem -> bindSavedMessagesItem(holder, item)
        }

        holder.itemView.tag = item
    }

    private fun bindContactItem(holder: ViewHolder, contact: ChatListItem.ContactItem) {
        holder.groupChatIcon.visibility = View.GONE
        val context = holder.itemView.context

        holder.lastMessage.text = when {
            contact.draft != null -> buildDraftText(contact.draft, context)
            contact.requestStatus != ChatListItem.REQUEST_NONE -> context.getString(
                if (contact.requestStatus == ChatListItem.REQUEST_DECLINED)
                    R.string.contact_request_declined_short else R.string.contact_request_pending_short
            )
            contact.lastMessageText.isNullOrEmpty() -> context.getString(R.string.empty_chat)
            else -> contact.lastMessageText
        }

        if (contact.requestStatus != ChatListItem.REQUEST_NONE) {
            holder.unreadCount.text = if (contact.requestStatus == ChatListItem.REQUEST_DECLINED) "!" else "?"
            holder.unreadCount.visibility = View.VISIBLE
        }

        holder.deliveredIcon.visibility = View.GONE
        holder.avatar.clearColorFilter()
        holder.avatar.setImageDrawable(contact.avatar ?: createPlaceholderAvatar(context, contact.name, contact.pubkey, 48, 16))
    }

    private fun bindGroupChatItem(holder: ViewHolder, groupChat: ChatListItem.GroupChatItem) {
        holder.groupChatIcon.visibility = View.VISIBLE
        holder.lastMessage.text = if (groupChat.draft != null) {
            buildDraftText(groupChat.draft, holder.itemView.context)
        } else {
            groupChat.lastMessageText ?: groupChat.description
        }
        holder.deliveredIcon.visibility = View.GONE
        holder.avatar.clearColorFilter()
        holder.avatar.setImageDrawable(
            groupChat.avatar ?: createPlaceholderAvatar(
                holder.itemView.context,
                groupChat.name,
                groupChat.chatId.toString().toByteArray(),
                48,
                16
            )
        )
    }

    private fun bindSavedMessagesItem(holder: ViewHolder, savedMessages: ChatListItem.SavedMessagesItem) {
        holder.groupChatIcon.visibility = View.GONE
        holder.deliveredIcon.visibility = View.GONE
        holder.lastMessage.text = if (savedMessages.draft != null) {
            buildDraftText(savedMessages.draft, holder.itemView.context)
        } else {
            savedMessages.lastMessageText ?: ""
        }
        holder.avatar.clearColorFilter()
        holder.avatar.setImageDrawable(savedMessages.avatar)
    }

    private fun buildDraftText(draft: StoredDraft, context: android.content.Context): SpannableString {
        val draftContent = when {
            !draft.text.isNullOrEmpty() && !draft.mediaUri.isNullOrEmpty() -> when (draft.mediaType) {
                1 -> "🖼️ ${draft.text}"
                3 -> "📄 ${draft.text}"
                else -> draft.text
            }
            !draft.text.isNullOrEmpty() -> draft.text
            !draft.mediaUri.isNullOrEmpty() -> when (draft.mediaType) {
                1 -> "🖼️ ${context.getString(R.string.draft_image)}"
                3 -> "📄 ${context.getString(R.string.draft_file)}"
                else -> context.getString(R.string.draft_attachment)
            }
            else -> ""
        }

        val draftLabel = context.getString(R.string.draft)
        val fullText = "$draftLabel: $draftContent"
        return SpannableString(fullText).apply {
            setSpan(
                ForegroundColorSpan(Color.rgb(220, 20, 60)),
                0,
                draftLabel.length + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    override fun getItemCount(): Int = visibleItems.size

    @SuppressLint("NotifyDataSetChanged")
    fun setContacts(items: List<ChatListItem>) {
        allItems = items
        applyFilter(query)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun filter(newQuery: String) {
        query = newQuery.trim().lowercase(Locale.getDefault())
        applyFilter(query)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun applyFilter(query: String) {
        visibleItems = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter { item ->
                val textPool = buildString {
                    append(item.name)
                    when (item) {
                        is ChatListItem.ContactItem -> append(' ').append(item.lastMessageText ?: "")
                        is ChatListItem.GroupChatItem -> append(' ').append(item.lastMessageText ?: "").append(' ').append(item.description)
                        is ChatListItem.SavedMessagesItem -> append(' ').append(item.lastMessageText ?: "")
                    }
                }.lowercase(Locale.getDefault())
                textPool.contains(query)
            }
        }
        notifyDataSetChanged()
    }

    fun setMessageDelivered(id: Long) {
        // Delivered status is no longer tracked in ChatListItem; the list will be refreshed on next data load.
    }
}
