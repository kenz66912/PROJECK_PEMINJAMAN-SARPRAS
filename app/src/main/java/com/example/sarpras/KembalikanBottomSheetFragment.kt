package com.example.sarpras

import KembalikanRequest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import com.example.sarpras.API.ApiRetrofit
import com.example.sarpras.API.ApiService
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class KembalikanBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var peminjamanData: PeminjamanModel
    private lateinit var api: ApiService

    // UI Elements
    private lateinit var ivItemPhoto: ImageView
    private lateinit var tvItemName: TextView
    private lateinit var tvBorrowDate: TextView
    private lateinit var tvQuantity: TextView
    private lateinit var tvConditionTitle: TextView
    private lateinit var rgCondition: RadioGroup
    private lateinit var rbBaik: RadioButton
    private lateinit var rbRusakRingan: RadioButton
    private lateinit var rbRusakBerat: RadioButton
    private lateinit var etNotes: TextInputEditText
    private lateinit var btnCancel: MaterialButton
    private lateinit var btnConfirmReturn: MaterialButton
    private lateinit var btnClose: ImageButton

    companion object {
        private const val ARG_PEMINJAMAN = "peminjaman_data"

        fun newInstance(peminjamanData: PeminjamanModel): KembalikanBottomSheetFragment {
            val fragment = KembalikanBottomSheetFragment()
            val args = Bundle()
            args.putSerializable(ARG_PEMINJAMAN, peminjamanData)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        peminjamanData = arguments?.getSerializable(ARG_PEMINJAMAN) as? PeminjamanModel
            ?: throw IllegalArgumentException("Peminjaman data is required")
        api = ApiRetrofit().endpoint
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_kembalikan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupData()
        setupListeners()
    }

    private fun initializeViews(view: View) {
        ivItemPhoto = view.findViewById(R.id.ivItemPhoto)
        tvItemName = view.findViewById(R.id.tvItemName)
        tvBorrowDate = view.findViewById(R.id.tvBorrowDate)
        tvQuantity = view.findViewById(R.id.tvQuantity)
        tvConditionTitle = view.findViewById(R.id.tvConditionTitle)
        rgCondition = view.findViewById(R.id.rgCondition)
        rbBaik = view.findViewById(R.id.rbBaik)
        rbRusakRingan = view.findViewById(R.id.rbRusakRingan)
        rbRusakBerat = view.findViewById(R.id.rbRusakBerat)
        etNotes = view.findViewById(R.id.etNotes)
        btnCancel = view.findViewById(R.id.btnCancel)
        btnConfirmReturn = view.findViewById(R.id.btnConfirmReturn)
        btnClose = view.findViewById(R.id.btnClose)
    }

    private fun setupData() {
        // Set item name
        val itemName = peminjamanData.nama_barang ?: peminjamanData.nama_ruangan ?: "Item"
        tvItemName.text = itemName

        // Set borrow date
        tvBorrowDate.text = "Dipinjam: ${peminjamanData.tanggal_pinjam}"

        // Set quantity
        tvQuantity.text = "Jumlah: ${peminjamanData.jumlah}"

        // Load image
        val imageUrl = ApiRetrofit.getImageUrl(peminjamanData.foto_barang ?: peminjamanData.foto_ruangan)

        if (imageUrl != null) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_item)
                .error(R.drawable.ic_item)
                .into(ivItemPhoto)
        } else {
            // Set default icon based on item type
            if (peminjamanData.id_barang != null) {
                ivItemPhoto.setImageResource(R.drawable.ic_item)
            } else {
                ivItemPhoto.setImageResource(R.drawable.ic_room)
            }
        }

        // Setup condition based on item type
        setupConditionBasedOnItemType()

        // Set default condition to "Baik"
        rgCondition.check(R.id.rbBaik)
    }

    private fun setupConditionBasedOnItemType() {
        val isBarang = peminjamanData.id_barang != null

        if (isBarang) {
            // Kondisi untuk BARANG
            tvConditionTitle.text = "Kondisi Barang Saat Dikembalikan"
            rbBaik.text = "Baik - Dalam kondisi baik"
            rbRusakRingan.text = "Rusak Ringan - Ada kerusakan kecil"
            rbRusakBerat.text = "Rusak Berat - Perlu diperbaiki"
        } else {
            // Kondisi untuk RUANGAN
            tvConditionTitle.text = "Kondisi Ruangan Saat Dikembalikan"
            rbBaik.text = "Baik - Ruangan bersih dan rapi"
            rbRusakRingan.text = "Rusak Ringan - Ada kerusakan kecil pada fasilitas"
            rbRusakBerat.text = "Rusak Berat - Perlu perbaikan fasilitas"
        }
    }

    private fun setupListeners() {
        btnClose.setOnClickListener { dismiss() }

        btnCancel.setOnClickListener { dismiss() }

        btnConfirmReturn.setOnClickListener {
            performReturn()
        }
    }

    private fun performReturn() {
        // Get selected condition
        val selectedConditionId = rgCondition.checkedRadioButtonId
        if (selectedConditionId == -1) {
            val itemType = if (peminjamanData.id_barang != null) "barang" else "ruangan"
            Toast.makeText(context, "Pilih kondisi $itemType", Toast.LENGTH_SHORT).show()
            return
        }

        val conditionRadioButton = view?.findViewById<RadioButton>(selectedConditionId)
        val condition = when (conditionRadioButton?.id) {
            R.id.rbBaik -> "Baik"
            R.id.rbRusakRingan -> "Rusak Ringan"
            R.id.rbRusakBerat -> "Rusak Berat"
            else -> "Baik"
        }

        val notes = etNotes.text.toString().trim()

        // Create return request
        val kembalikanRequest = KembalikanRequest(
            id_pinjam = peminjamanData.id_pinjam,
            kondisi_setelah = condition,
            catatan = notes
        )

        // Show loading state
        btnConfirmReturn.isEnabled = false
        btnConfirmReturn.text = "Memproses..."

        // Call API
        api.kembalikanBarang(kembalikanRequest).enqueue(object : Callback<SimpleResponse> {
            override fun onResponse(call: Call<SimpleResponse>, response: Response<SimpleResponse>) {
                if (response.isSuccessful) {
                    val returnResponse = response.body()
                    if (returnResponse?.success == true) {
                        Toast.makeText(context, "Pengembalian berhasil!", Toast.LENGTH_SHORT).show()
                        // Notify parent activity to refresh data
                        if (isAdded && activity != null && !activity!!.isFinishing) {
                            (activity as? MenuPengembalianUserActivity)?.refreshData()
                        }
                        dismiss()
                    } else {
                        Toast.makeText(context, returnResponse?.message ?: "Pengembalian gagal", Toast.LENGTH_SHORT).show()
                        resetButton()
                    }
                } else {
                    Toast.makeText(context, "Terjadi kesalahan", Toast.LENGTH_SHORT).show()
                    resetButton()
                }
            }

            override fun onFailure(call: Call<SimpleResponse>, t: Throwable) {
                Toast.makeText(context, "Koneksi gagal: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
                resetButton()
            }
        })
    }

    private fun resetButton() {
        btnConfirmReturn.isEnabled = true
        btnConfirmReturn.text = "Kembalikan"
    }

    fun show(fragmentManager: FragmentManager) {
        show(fragmentManager, tag)
    }
}
