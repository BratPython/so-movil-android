package com.example.oneuilauncher.apps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.oneuilauncher.databinding.FragmentPhoneBinding
import com.example.oneuilauncher.R

class PhoneFragment : Fragment() {

    private var _binding: FragmentPhoneBinding? = null
    private val binding get() = _binding!!
    private val currentNumber = StringBuilder()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhoneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTabs()
        setupKeypad()
        
        if (checkPermission()) {
            loadContacts()
        } else {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE), 100)
        }

        binding.btnCall.setOnClickListener {
            val number = currentNumber.toString()
            if (number.isNotEmpty()) {
                makeCall(number)
            } else {
                Toast.makeText(context, getString(R.string.phone_enter_number), Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnBackspace.setOnClickListener {
            if (currentNumber.isNotEmpty()) {
                currentNumber.deleteCharAt(currentNumber.length - 1)
                updateDisplay()
            }
        }
        
        binding.btnBackspace.setOnLongClickListener {
            currentNumber.clear()
            updateDisplay()
            true
        }
    }

    private fun setupTabs() {
        binding.tabContacts.setOnClickListener {
            binding.contactsList.visibility = View.VISIBLE
            binding.keypadContainer.visibility = View.GONE
            binding.tabContacts.setTextColor(ContextCompat.getColor(requireContext(), R.color.one_ui_primary))
            binding.tabKeypad.setTextColor(ContextCompat.getColor(requireContext(), R.color.one_ui_text_secondary))
        }

        binding.tabKeypad.setOnClickListener {
            binding.contactsList.visibility = View.GONE
            binding.keypadContainer.visibility = View.VISIBLE
            binding.tabContacts.setTextColor(ContextCompat.getColor(requireContext(), R.color.one_ui_text_secondary))
            binding.tabKeypad.setTextColor(ContextCompat.getColor(requireContext(), R.color.one_ui_primary))
        }
    }

    private fun setupKeypad() {
        val grid = binding.keypadGrid
        for (i in 0 until grid.childCount) {
            val view = grid.getChildAt(i)
            if (view is android.widget.Button) {
                view.setOnClickListener {
                    currentNumber.append(view.text)
                    updateDisplay()
                }
            }
        }
    }

    private fun updateDisplay() {
        binding.inputNumber.text = currentNumber.toString()
    }

    private fun checkPermission(): Boolean {
        val readContacts = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
        val callPhone = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        return readContacts && callPhone
    }

    private fun loadContacts() {
        val contactList = mutableListOf<Contact>()
        val cursor = requireContext().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (it.moveToNext()) {
                if (nameIndex >= 0 && numberIndex >= 0) {
                    val name = it.getString(nameIndex)
                    val number = it.getString(numberIndex)
                    contactList.add(Contact(name, number))
                }
            }
        }

        binding.contactsList.layoutManager = LinearLayoutManager(context)
        binding.contactsList.adapter = ContactAdapter(contactList) { contact ->
            // Switch to keypad and dial
            binding.tabKeypad.performClick()
            currentNumber.clear()
            currentNumber.append(contact.number)
            updateDisplay()
        }
    }

    private fun makeCall(number: String) {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(Intent.ACTION_CALL)
            intent.data = Uri.parse("tel:$number")
            startActivity(intent)
        } else {
            Toast.makeText(context, getString(R.string.permission_required), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
