package id.russimobiledroidx.androidtest

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import id.russimobiledroidx.androidtest.adapter.UserAdapter
import id.russimobiledroidx.androidtest.database.UserDatabase
import id.russimobiledroidx.androidtest.databinding.ActivityMainBinding
import id.russimobiledroidx.androidtest.repository.UserRepository
import id.russimobiledroidx.androidtest.viewmodel.UserViewModel
import id.russimobiledroidx.androidtest.viewmodel.UserViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userAdapter: UserAdapter
    private lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupViewModel()
        observeViewModel()
        userViewModel.fetchUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = userAdapter
    }

    private fun setupViewModel() {
        val userDao = UserDatabase.getDatabase(applicationContext).userDao()
        val repository = UserRepository(userDao)
        val factory = UserViewModelFactory(repository)
        userViewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]
    }

    private fun observeViewModel() {
        userViewModel.users.observe(this) { users ->
            userAdapter.submitList(users)
        }

        userViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }

        userViewModel.error.observe(this) { error ->
            binding.errorText.visibility = if (error != null) android.view.View.VISIBLE else android.view.View.GONE
            binding.errorText.text = error
        }
    }
}