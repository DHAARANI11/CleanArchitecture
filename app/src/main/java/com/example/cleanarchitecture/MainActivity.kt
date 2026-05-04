package com.example.cleanarchitecture

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cleanarchitecture.domain.model.User
import com.example.cleanarchitecture.presentation.di.DependencyInjection
import com.example.cleanarchitecture.presentation.ui.FormEvent
import com.example.cleanarchitecture.presentation.ui.MainViewModel
import com.example.cleanarchitecture.presentation.ui.UserAdapter
import com.example.cleanarchitecture.presentation.ui.UserUiState
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: UserAdapter
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSubmit: Button
    private lateinit var btnCancel: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initViews()
        setupViewModel()
        setupRecyclerView()
        observeViewModel()
        setupClickListeners()
    }
    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnCancel = findViewById(R.id.btnCancel)
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
    }
    private fun setupViewModel() {
        viewModel = DependencyInjection.provideMainViewModel(this)
    }
    private fun setupRecyclerView() {
        adapter = UserAdapter(
            onEditClick = { user ->
                viewModel.editUser(user)
                btnSubmit.text = "Update"
            },
            onDeleteClick = { user ->
                showDeleteConfirmationDialog(user)
            }
        )
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.name.collect { name ->
                etName.setText(name)
            }
        }
        lifecycleScope.launch {
            viewModel.email.collect { email ->
                etEmail.setText(email)
            }
        }
        lifecycleScope.launch {
            viewModel.phone.collect { phone ->
                etPhone.setText(phone)
            }
        }
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is UserUiState.Loading -> {
                        progressBar.visibility = android.view.View.VISIBLE
                        recyclerView.visibility = android.view.View.GONE
                    }
                    is UserUiState.Success -> {
                        progressBar.visibility = android.view.View.GONE
                        recyclerView.visibility = android.view.View.VISIBLE
                        adapter.submitList(state.users)
                    }
                    is UserUiState.Error -> {
                        progressBar.visibility = android.view.View.GONE
                        Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
    private fun setupClickListeners() {
        btnSubmit.setOnClickListener {
            viewModel.handleFormEvent(FormEvent.Submit)
            btnSubmit.text = "Submit"
        }
        btnCancel.setOnClickListener {
            viewModel.handleFormEvent(FormEvent.Reset)
            btnSubmit.text = "Submit"
        }
        etName.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.handleFormEvent(FormEvent.NameChanged(s.toString()))
            }
        })
        etEmail.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.handleFormEvent(FormEvent.EmailChanged(s.toString()))
            }
        })
        etPhone.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                viewModel.handleFormEvent(FormEvent.PhoneChanged(s.toString()))
            }
        })
    }
    private fun showDeleteConfirmationDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete ${user.name}?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteUser(user.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}