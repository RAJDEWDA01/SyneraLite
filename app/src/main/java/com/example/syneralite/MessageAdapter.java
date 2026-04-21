package com.example.syneralite;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<Message> messageList;

    public MessageAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);

        if (message.isSentByMe()) {
            holder.layoutSent.setVisibility(View.VISIBLE);
            holder.layoutReceived.setVisibility(View.GONE);
            holder.textSent.setText(message.getContent());
            holder.textSentStatus.setText(
                    holder.itemView.getContext().getString(
                            message.isSeen() ? R.string.message_status_seen : R.string.message_status_sent
                    )
            );
        } else {
            holder.layoutReceived.setVisibility(View.VISIBLE);
            holder.layoutSent.setVisibility(View.GONE);
            holder.textReceived.setText(message.getContent());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public void replaceMessages(List<Message> newMessages) {
        int oldSize = messageList.size();
        if (oldSize > 0) {
            messageList.clear();
            notifyItemRangeRemoved(0, oldSize);
        }

        if (newMessages == null || newMessages.isEmpty()) {
            return;
        }

        messageList.addAll(new ArrayList<>(newMessages));
        notifyItemRangeInserted(0, newMessages.size());
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout layoutSent;
        final LinearLayout layoutReceived;
        final TextView textSent;
        final TextView textReceived;
        final TextView textSentStatus;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutSent = itemView.findViewById(R.id.layoutSent);
            layoutReceived = itemView.findViewById(R.id.layoutReceived);
            textSent = itemView.findViewById(R.id.textSent);
            textReceived = itemView.findViewById(R.id.textReceived);
            textSentStatus = itemView.findViewById(R.id.textSentStatus);
        }
    }
}
