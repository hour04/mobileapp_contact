package com.example.myfinalproject.ui.view

import android.Manifest
import android.content.ContentResolver
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myfinalproject.data.repository.AddContactAdapter
import com.example.myfinalproject.R
import com.example.myfinalproject.data.repository.SelectableContact
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class AddContactFragment : Fragment() {

    private lateinit var adapter: AddContactAdapter
    private lateinit var doneButton: MaterialButton
    private val contactsList = mutableListOf<SelectableContact>()

    companion object {
        const val ADD_CONTACT_REQUEST_KEY = "add_contact_request"
        const val SELECTED_CONTACT_ID_KEY = "selected_contact_id"
        const val SELECTED_CONTACT_NAME_KEY = "selected_contact_name"
        const val SELECTED_CONTACT_PHONE_KEY = "selected_contact_phone"
        const val SELECTED_CONTACT_PHOTO_KEY = "selected_contact_photo"
        const val PERMISSIONS_REQUEST_READ_CONTACTS = 100
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_contact, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val addContactsRecyclerView: RecyclerView = view.findViewById(R.id.add_contacts_recycler_view)
        doneButton = view.findViewById(R.id.done_button)

        adapter = AddContactAdapter(contactsList) { selectedContact ->
            doneButton.isEnabled = selectedContact != null
        }
        addContactsRecyclerView.adapter = adapter
        addContactsRecyclerView.layoutManager = LinearLayoutManager(context)

        doneButton.isEnabled = false

        checkContactPermissions()

        doneButton.setOnClickListener {
            val selectedContact = adapter.getSelectedContact()
            if (selectedContact != null) {
                parentFragmentManager.setFragmentResult(
                    ADD_CONTACT_REQUEST_KEY,
                    Bundle().apply {
                        putString(SELECTED_CONTACT_ID_KEY, selectedContact.contactId)
                        putString(SELECTED_CONTACT_NAME_KEY, selectedContact.name)
                        putString(SELECTED_CONTACT_PHONE_KEY, selectedContact.phoneNumber)
                        putString(SELECTED_CONTACT_PHOTO_KEY, selectedContact.photoUri)
                    }
                )
            }
            parentFragmentManager.popBackStack()
        }

        view.findViewById<MaterialToolbar>(R.id.toolbar)?.apply {
            setNavigationOnClickListener {
                parentFragmentManager.popBackStack()
            }
        }
    }

    private fun checkContactPermissions() {
        Log.d("AddContactFragment", "Checking contact permissions...")
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Log.d("AddContactFragment", "Permission not granted, requesting...")
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), PERMISSIONS_REQUEST_READ_CONTACTS)
        } else {
            Log.d("AddContactFragment", "Permission already granted, loading contacts...")
            loadContacts()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_READ_CONTACTS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("AddContactFragment", "Permission granted by user, loading contacts...")
                loadContacts()
            } else {
                Log.d("AddContactFragment", "Permission denied by user.")
                Snackbar.make(requireView(), "Permission is required to add contacts.", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun loadContacts() {
        contactsList.clear()
        val resolver: ContentResolver = requireActivity().contentResolver
        val cursor = resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            ),
            null, null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            Log.d("AddContactFragment", "Contacts cursor count: ${it.count}")
            val contactIdIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val photoUriIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)

            if (nameIndex != -1 && numberIndex != -1) {
                while (it.moveToNext()) {
                    val contactId = it.getString(contactIdIndex)
                    val name = it.getString(nameIndex)
                    val number = it.getString(numberIndex)
                    val photoUri = it.getString(photoUriIndex)

                    if (!name.isNullOrBlank() && !number.isNullOrBlank()) {
                        // Create the SelectableContact object with the new photoUri field
                        contactsList.add(SelectableContact(contactId, name, number, photoUri))
                    }
                }
            }
        }
        adapter.notifyDataSetChanged()
    }
}