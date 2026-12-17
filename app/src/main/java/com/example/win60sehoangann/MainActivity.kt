package com.example.win60sehoangann

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val TARGET_VID = 0x38A6
    private val TARGET_PID = 0x291A

    private val bgDark = Color.parseColor("#0D0D0F")
    private val cardDark = Color.parseColor("#18181C")
    private val accentRed = Color.parseColor("#E50914")
    private val textPrimary = Color.parseColor("#FFFFFF")
    private val textSecondary = Color.parseColor("#A0A0A8")

    private lateinit var statusText: TextView
    private var selectedColorHex = "#E50914"
    private var currentEffect = "Static (Tĩnh)"
    private var currentBrightness = 80
    private var currentSpeed = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(bgDark)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 60)
        }
        scrollView.addView(rootLayout)

        val titleText = TextView(this).apply {
            text = "WIN60HE CUSTOM"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentRed)
            gravity = Gravity.CENTER
        }
        val subtitleText = TextView(this).apply {
            text = "HOANGAN • AULA WIN60 HE SE"
            textSize = 13f
            setTextColor(textSecondary)
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 36)
        }
        rootLayout.addView(titleText)
        rootLayout.addView(subtitleText)

        val usbCard = createCard()
        statusText = TextView(this).apply {
            text = "Trạng thái: Chưa kết nối WIN60SE"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textPrimary)
            setPadding(0, 0, 0, 20)
        }
        val scanBtn = createActionButton("QUÉT THIẾT BỊ USB OTG") {
            checkUsbKeyboard()
        }
        usbCard.addView(statusText)
        usbCard.addView(scanBtn)
        rootLayout.addView(usbCard)

        val colorCard = createCard()
        colorCard.addView(createSectionTitle("CHỌN MÀU RGB"))

        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 8)
        }
        val presetColors = listOf("#E50914", "#00E5FF", "#00E676", "#D500F9", "#FFD600", "#FFFFFF")
        for (hex in presetColors) {
            val dot = TextView(this).apply {
                val size = 100
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(12, 0, 12, 0)
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor(hex))
                    setStroke(4, Color.parseColor("#33333A"))
                }
                setOnClickListener {
                    selectedColorHex = hex
                    Toast.makeText(this@MainActivity, "Đã chọn màu: $hex", Toast.LENGTH_SHORT).show()
                }
            }
            colorRow.addView(dot)
        }
        colorCard.addView(colorRow)
        rootLayout.addView(colorCard)

        val sliderCard = createCard()
        sliderCard.addView(createSectionTitle("ĐỘ SÁNG & TỐC ĐỘ"))

        val brightnessLabel = TextView(this).apply {
            text = "Độ sáng: $currentBrightness%"
            setTextColor(textPrimary)
            setPadding(0, 16, 0, 4)
        }
        val brightnessBar = SeekBar(this).apply {
            max = 100
            progress = currentBrightness
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    currentBrightness = progress
                    brightnessLabel.text = "Độ sáng: $progress%"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        val speedLabel = TextView(this).apply {
            text = "Tốc độ: $currentSpeed%"
            setTextColor(textPrimary)
            setPadding(0, 24, 0, 4)
        }
        val speedBar = SeekBar(this).apply {
            max = 100
            progress = currentSpeed
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    currentSpeed = progress
                    speedLabel.text = "Tốc độ: $progress%"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        sliderCard.addView(brightnessLabel)
        sliderCard.addView(brightnessBar)
        sliderCard.addView(speedLabel)
        sliderCard.addView(speedBar)
        rootLayout.addView(sliderCard)

        val effectCard = createCard()
        effectCard.addView(createSectionTitle("HIỆU ỨNG LED"))
        val effects = listOf("Static (Tĩnh)", "Breathing (Nhịp thở)", "Rainbow Wave (Cầu vồng)", "Reactive (Theo phím)")
        for (effect in effects) {
            val btn = Button(this).apply {
                text = effect
                isAllCaps = false
                setTextColor(textPrimary)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#24242A"))
                    cornerRadius = 20f
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 12, 0, 0) }
                setOnClickListener {
                    currentEffect = effect
                    Toast.makeText(this@MainActivity, "Hiệu ứng: $effect", Toast.LENGTH_SHORT).show()
                }
            }
            effectCard.addView(btn)
        }
        rootLayout.addView(effectCard)

        val applyBtn = createActionButton("ÁP DỤNG CẤU HÌNH LED") {
            Toast.makeText(
                this,
                "Đã lưu: $currentEffect | Màu: $selectedColorHex | Sáng: $currentBrightness%",
                Toast.LENGTH_SHORT
            ).show()
        }
        rootLayout.addView(applyBtn)

        setContentView(scrollView)
    }

    private fun checkUsbKeyboard() {
        val usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
        val deviceList = usbManager.deviceList
        var foundDevice: UsbDevice? = null

        for (device in deviceList.values) {
            if (device.vendorId == TARGET_VID && device.productId == TARGET_PID) {
                foundDevice = device
                break
            }
        }

        if (foundDevice != null) {
            statusText.text = "Đã tìm thấy: WIN60SE (${foundDevice.interfaceCount} interfaces)"
            statusText.setTextColor(Color.parseColor("#00E676"))
            Toast.makeText(this, "Kết nối OK! Sẵn sàng gửi lệnh HID.", Toast.LENGTH_SHORT).show()
        } else {
            statusText.text = "Chưa thấy bàn phím (Đã quét ${deviceList.size} thiết bị USB)"
            statusText.setTextColor(accentRed)
            Toast.makeText(this, "Hãy cắm cáp OTG vào bàn phím WIN60SE", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 32, 36, 32)
            background = GradientDrawable().apply {
                setColor(cardDark)
                cornerRadius = 28f
                setStroke(2, Color.parseColor("#2A2A32"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 28) }
        }
    }

    private fun createSectionTitle(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentRed)
        }
    }

    private fun createActionButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(accentRed)
                cornerRadius = 22f
            }
            setOnClickListener { onClick() }
        }
    }
}
