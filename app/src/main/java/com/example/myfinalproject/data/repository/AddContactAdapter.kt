package com.example.myfinalproject.data.repository

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myfinalproject.R
import de.hdodenhof.circleimageview.CircleImageView

class AddContactAdapter(
    private val contacts: List<SelectableContact>,
    private val onContactSelected: (SelectableContact?) -> Unit
) : RecyclerView.Adapter<AddContactAdapter.AddContactViewHolder>() {

    private var selectedContact: SelectableContact? = null

    fun getSelectedContact(): SelectableContact? = selectedContact

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddContactViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_add_contact, parent, false)
        return AddContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.bind(contact, contact == selectedContact) {
            val previousSelectedPosition = contacts.indexOf(selectedContact)

            if (selectedContact != contact) {
                selectedContact = contact
                if (previousSelectedPosition != -1) {
                    notifyItemChanged(previousSelectedPosition)
                }
                notifyItemChanged(position)
                onContactSelected(contact)
            } else {
                selectedContact = null
                notifyItemChanged(position)
                onContactSelected(null)
            }
        }
    }

    override fun getItemCount(): Int = contacts.size

    class AddContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val profileImage: CircleImageView = itemView.findViewById(R.id.profile_image)
        private val contactName: TextView = itemView.findViewById(R.id.contact_name)
        private val contactNumber: TextView = itemView.findViewById(R.id.contact_number)
        private val radioButton: RadioButton = itemView.findViewById(R.id.select_radio_button)

        fun bind(contact: SelectableContact, isSelected: Boolean, onSelect: () -> Unit) {
            // Load photo using Glide from the URI
            if (contact.photoUri != null) {
                Glide.with(itemView.context)
                    .load(contact.photoUri)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(profileImage)
            } else {
                // If there's no URI, set a local placeholder drawable
                profileImage.setImageResource(R.drawable.ic_launcher_foreground)
            }

            contactName.text = contact.name
            contactNumber.text = contact.phoneNumber
            radioButton.isChecked = isSelected

            itemView.setOnClickListener { onSelect() }
            radioButton.setOnClickListener { onSelect() }
        }
    }
}