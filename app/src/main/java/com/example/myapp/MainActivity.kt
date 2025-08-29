package com.example.myapp

import android.content.DialogInterface
import android.os.Bundle
import android.view.KeyEvent
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.myapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    var binding: ActivityMainBinding? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding!!.root)
        replaceFragment(ScannerFragment())

        binding!!.bottomNavigationView.setOnItemSelectedListener { item: MenuItem ->
            when (item.itemId) {
                R.id.EscanerSIM -> replaceFragment(ScannerFragment())
                R.id.SerieSIM -> replaceFragment(SeriesFragment())
                R.id.infor -> replaceFragment(AboutFragment())
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.containerview, fragment)
        fragmentTransaction.commit()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val alert = AlertDialog.Builder(this)
            alert.setMessage("¿Desea salir de la Aplicacion?")
                .setCancelable(false)
                .setPositiveButton("Si") { dialog: DialogInterface?, which: Int -> finish() }
                .setNegativeButton("No") { dialog: DialogInterface, which: Int -> dialog.cancel() }
            val Titulo = alert.create()
            Titulo.setTitle("Salida")
            Titulo.show()
        }
        return super.onKeyDown(keyCode, event)
    }
}