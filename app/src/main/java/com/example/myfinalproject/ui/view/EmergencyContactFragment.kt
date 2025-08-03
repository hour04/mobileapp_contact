package com.example.myfinalproject.ui.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myfinalproject.data.repository.EmergencyContactAdapter
import com.example.myfinalproject.R
import com.example.myfinalproject.data.model.Contact
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

class EmergencyContactFragment : Fragment() {

    private lateinit var contactsRecyclerView: RecyclerView
    private lateinit var emergencyContactAdapter: EmergencyContactAdapter
    private val contactsList = mutableListOf<Contact>()
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        firestore = FirebaseFirestore.getInstance()
        return inflater.inflate(R.layout.fragment_emergency_contact, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contactsRecyclerView = view.findViewById(R.id.contacts_recycler_view)
        emergencyContactAdapter = EmergencyContactAdapter(contactsList)
        contactsRecyclerView.adapter = emergencyContactAdapter
        contactsRecyclerView.layoutManager = LinearLayoutManager(context)

        parentFragmentManager.setFragmentResultListener(AddContactFragment.ADD_CONTACT_REQUEST_KEY, this) { requestKey, bundle ->
            Log.d("EmergencyContactFragment", "Received result from AddContactFragment")
            val selectedContactId = bundle.getString(AddContactFragment.SELECTED_CONTACT_ID_KEY)
            val selectedContactName = bundle.getString(AddContactFragment.SELECTED_CONTACT_NAME_KEY)
            val selectedContactPhone = bundle.getString(AddContactFragment.SELECTED_CONTACT_PHONE_KEY)
            val selectedContactPhotoUri = bundle.getString(AddContactFragment.SELECTED_CONTACT_PHOTO_KEY)

            if (selectedContactId != null && selectedContactName != null && selectedContactPhone != null) {
                Log.d("EmergencyContactFragment", "Adding new contact: $selectedContactName, Phone: $selectedContactPhone, Photo URI: $selectedContactPhotoUri")

                if (contactsList.any { it.contactId == selectedContactId }) {
                    Snackbar.make(view, "$selectedContactName is already an emergency contact.", Snackbar.LENGTH_SHORT).show()
                } else {
                    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous_user"
                    val newContact = Contact(
                        contactId = selectedContactId,
                        userId = currentUserId,
                        name = selectedContactName,
                        phone = selectedContactPhone,
                        photoUri = selectedContactPhotoUri,
                        lastMessage = "New emergency contact added"
                    )

                    // Log the created object before saving to Firestore for debugging
                    Log.d("EmergencyContactFragment", "Attempting to save contact: $newContact")

                    contactsList.add(0, newContact)
                    emergencyContactAdapter.notifyItemInserted(0)
                    contactsRecyclerView.scrollToPosition(0)
                    saveContactToFirestore(newContact)
                    Snackbar.make(view, "$selectedContactName added successfully!", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        val addContactCard: MaterialCardView = view.findViewById(R.id.add_contact_card)
        addContactCard.setOnClickListener {
            val transaction = parentFragmentManager.beginTransaction()
            transaction.replace(R.id.fragment_container, AddContactFragment())
            transaction.addToBackStack(null)
            transaction.commit()
        }

        loadEmergencyContactsFromFirestore()
    }

    private fun saveContactToFirestore(contact: Contact) {
        val contactsCollection = firestore.collection("emergency_contacts")
        contactsCollection.add(contact)
            .addOnSuccessListener { documentReference ->
                Log.d("Firestore", "Contact added with ID: ${documentReference.id}")
                Snackbar.make(requireView(), "${contact.name} added to Firebase!", Snackbar.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error adding contact", e)
                Snackbar.make(requireView(), "Error adding contact to Firebase.", Snackbar.LENGTH_SHORT).show()
            }
    }

    private fun loadEmergencyContactsFromFirestore() {
        firestore.collection("emergency_contacts")
            .get()
            .addOnSuccessListener { result ->
                contactsList.clear()
                for (document in result) {
                    val contact = document.toObject(Contact::class.java)
                    contactsList.add(contact)
                }
                emergencyContactAdapter.notifyDataSetChanged()
                Log.d("Firestore", "Successfully loaded ${contactsList.size} contacts from Firestore.")
                if (contactsList.isEmpty()) {
                    loadInitialEmergencyContacts()
                }
            }
            .addOnFailureListener { exception ->
                Log.w("Firestore", "Error getting documents.", exception)
                loadInitialEmergencyContacts()
            }
    }

    private fun loadInitialEmergencyContacts() {
        if (contactsList.isEmpty()) {
            contactsList.addAll(
                listOf(
                    Contact(
                        contactId = "1",
                        userId = "user1",
                        name = "Police Station",
                        phone = "911",
                        photoUri = null,
                        lastMessage = "You sent emergency to Polic..."
                    ),
                    Contact(
                        contactId = "2",
                        userId = "user1",
                        name = "Jane Smith",
                        phone = "+1234567890",
                        photoUri = null,
                        lastMessage = "You sent emergency to Jane..."
                    ),
                    Contact(
                        contactId = "3",
                        userId = "user1",
                        name = "Jonh Doe",
                        phone = "+0987654321",
                        photoUri = null,
                        lastMessage = "Nicole you okay?",
                        unreadCount = 1
                    ),
                    Contact(
                        contactId = "4",
                        userId = "user1",
                        name = "Layla Hal",
                        phone = "+1122334455",
                        photoUri = null,
                        lastMessage = "You: I'm okay, Jane have come"
                    ),
                    Contact(
                        contactId = "5",
                        userId = "user1",
                        name = "Jake Sim",
                        phone = "+9988776655",
                        photoUri = null,
                        lastMessage = "Tell me when you arrive ho...",
                        unreadCount = 1
                    )
                )
            )
            emergencyContactAdapter.notifyDataSetChanged()
        }
    }
}