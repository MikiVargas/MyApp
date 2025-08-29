package com.example.myapp

import android.os.Bundle
import android.telephony.SmsManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions

/**
 * A simple [Fragment] subclass.
 * Use the [ScannerFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ScannerFragment : Fragment() {
    private var edPDA: EditText? = null
    private var edPinPDA: EditText? = null
    private var SerieIccid: EditText? = null
    private var Scan_sim: Button? = null
    private var EnviarSMS: Button? = null

    // TODO: Rename and change types of parameters
    private var mParam1: String? = null
    private var mParam2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (arguments != null) {
            mParam1 = arguments!!.getString(ARG_PARAM1)
            mParam2 = arguments!!.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? { //on_create

        val vista_scan = inflater.inflate(R.layout.fragment_scanner, container, false)
        edPDA = vista_scan.findViewById<View>(R.id.edit_CodPDA) as EditText
        edPinPDA = vista_scan.findViewById<View>(R.id.edit_pinpda) as EditText
        SerieIccid = vista_scan.findViewById<View>(R.id.edit_serie_iccid) as EditText
        Scan_sim = vista_scan.findViewById<View>(R.id.btn_scan) as Button
        EnviarSMS = vista_scan.findViewById<View>(R.id.btn_enviarsms) as Button

        EnviarSMS!!.setOnClickListener {
            if (edPDA!!.length() == 0) {
                edPDA!!.error = "El Campo esta vacío"
            }
            if (edPinPDA!!.length() == 0) {
                edPinPDA!!.error = "El Campo esta vacío"
            }
            if (SerieIccid!!.length() == 0) {
                SerieIccid!!.error = "El Campo esta vacío"
            }
            if (edPDA!!.length() != 0 && edPinPDA!!.length() != 0 && SerieIccid!!.length() != 0) {
                val corte = SerieIccid!!.text.toString()
                val corte2 = corte.substring(10)
                val nrosms = "475"
                val sms = String.format(
                    "%s*%s*%s",
                    edPDA!!.text.toString(),
                    corte2.toString(),
                    edPinPDA!!.text.toString()
                )
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(nrosms.toString(), null, sms.toString(), null, null)
                Toast.makeText(context, "Activando SIM", Toast.LENGTH_SHORT).show()
            }
        }

        Scan_sim!!.setOnClickListener(object : View.OnClickListener {
            // listener
            override fun onClick(view: View) { // onclick

                scan_sim.launch(ScanOptions())
            } // fin onclick

            private val scan_sim = registerForActivityResult(
                ScanContract()
            ) { result: ScanIntentResult ->
                if (result.contents == null) {
                    Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
                } else {
                    SerieIccid!!.setText(result.contents.toString())
                }
            }


            private fun scan_sim() {
                val options = ScanOptions()
                options.setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
                options.setPrompt("Escanear SIM TIGO")
                options.setCameraId(0)
                options.setBeepEnabled(true)
                options.setOrientationLocked(false)
                options.setBarcodeImageEnabled(true)
                scan_sim.launch(options)
            }
        }) // fin listener

        return vista_scan
    } //fin on_create


    companion object {
        // TODO: Rename parameter arguments, choose names that match
        // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @return A new instance of fragment ScannerFragment.
         */
        // TODO: Rename and change types and number of parameters
        fun newInstance(): ScannerFragment {
            val args = Bundle()

            val fragment = ScannerFragment()
            fragment.arguments = args
            return fragment
        }
    }
}