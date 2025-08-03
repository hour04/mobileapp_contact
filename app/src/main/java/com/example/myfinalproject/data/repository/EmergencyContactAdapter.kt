package com.example.myfinalproject.data.repository

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide // Add this import
import com.example.myfinalproject.R
import com.example.myfinalproject.data.model.Contact

class EmergencyContactAdapter(private val contacts: List<Contact>) :
    RecyclerView.Adapter<EmergencyContactAdapter.ContactViewHolder>() {

    // This creates the individual row's view from the XML layout.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_emergency_contact, parent, false)
        return ContactViewHolder(view)
    }

    // This binds the data from your `Contact` object to the views in the row.
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.bind(contact)
    }

    // This tells the RecyclerView how many items are in the list.
    override fun getItemCount(): Int = contacts.size

    // This class holds the references to the views in each row.
    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val profileImage: ImageView = itemView.findViewById(R.id.profile_image)
        private val contactName: TextView = itemView.findViewById(R.id.contact_name)
        private val lastMessage: TextView = itemView.findViewById(R.id.last_message)
        private val unreadBadge: TextView = itemView.findViewById(R.id.unread_badge)

        fun bind(contact: Contact) {
            // Use Glide to load the image from the photoUri
            if (contact.photoUri != null) {
                Glide.with(itemView.context)
                    .load(contact.photoUri)
                    .placeholder(R.drawable.ic_launcher_foreground) // Use a placeholder drawable
                    .into(profileImage)
            } else {
                // If there's no photo URI, set a default local image
                profileImage.setImageResource(R.drawable.ic_launcher_foreground)
            }

            contactName.text = contact.name
            lastMessage.text = contact.lastMessage

            // Show or hide the unread badge based on the count
            if (contact.unreadCount > 0) {
                unreadBadge.text = contact.unreadCount.toString()
                unreadBadge.isVisible = true
            } else {
                unreadBadge.isVisible = false
            }
        }
    }
}