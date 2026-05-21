package com.convertx.app.data.local

object CurrencyMetadata {

    data class CurrencyInfo(
        val code: String,
        val name: String,
        val symbol: String,
        val flag: String
    )

    val all = listOf(
        CurrencyInfo("USD", "US Dollar", "$", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "€", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "£", "🇬🇧"),
        CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳"),
        CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵"),
        CurrencyInfo("CAD", "Canadian Dollar", "C$", "🇨🇦"),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF", "🇨🇭"),
        CurrencyInfo("CNY", "Chinese Yuan", "¥", "🇨🇳"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬"),
        CurrencyInfo("AED", "UAE Dirham", "د.إ", "🇦🇪"),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼", "🇸🇦"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "🇭🇰"),
        CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷"),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷"),
        CurrencyInfo("MXN", "Mexican Peso", "MX$", "🇲🇽"),
        CurrencyInfo("RUB", "Russian Ruble", "₽", "🇷🇺"),
        CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦"),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩"),
        CurrencyInfo("PKR", "Pakistani Rupee", "₨", "🇵🇰"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs", "🇱🇰"),
        CurrencyInfo("NPR", "Nepalese Rupee", "Rs", "🇳🇵"),
        CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "🇮🇩"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "🇲🇾"),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳"),
        CurrencyInfo("SEK", "Swedish Krona", "kr", "🇸🇪"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr", "🇳🇴"),
        CurrencyInfo("DKK", "Danish Krone", "kr", "🇩🇰"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "🇳🇿"),
        CurrencyInfo("EGP", "Egyptian Pound", "E£", "🇪🇬"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬"),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh", "🇰🇪"),
        CurrencyInfo("GHS", "Ghanaian Cedi", "₵", "🇬🇭"),
        CurrencyInfo("QAR", "Qatari Riyal", "QR", "🇶🇦"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KD", "🇰🇼"),
        CurrencyInfo("BHD", "Bahraini Dinar", "BD", "🇧🇭"),
        CurrencyInfo("OMR", "Omani Rial", "OR", "🇴🇲"),
        CurrencyInfo("JOD", "Jordanian Dinar", "JD", "🇯🇴"),
        CurrencyInfo("ILS", "Israeli Shekel", "₪", "🇮🇱"),
        CurrencyInfo("PLN", "Polish Zloty", "zł", "🇵🇱"),
        CurrencyInfo("CZK", "Czech Koruna", "Kč", "🇨🇿"),
        CurrencyInfo("HUF", "Hungarian Forint", "Ft", "🇭🇺"),
        CurrencyInfo("RON", "Romanian Leu", "lei", "🇷🇴"),
        CurrencyInfo("BGN", "Bulgarian Lev", "лв", "🇧🇬"),
        CurrencyInfo("HRK", "Croatian Kuna", "kn", "🇭🇷"),
        CurrencyInfo("UAH", "Ukrainian Hryvnia", "₴", "🇺🇦"),
        CurrencyInfo("TWD", "Taiwan Dollar", "NT$", "🇹🇼"),
        CurrencyInfo("CLP", "Chilean Peso", "CLP$", "🇨🇱"),
        CurrencyInfo("COP", "Colombian Peso", "COP$", "🇨🇴"),
        CurrencyInfo("PEN", "Peruvian Sol", "S/", "🇵🇪"),
        CurrencyInfo("ARS", "Argentine Peso", "AR$", "🇦🇷"),
        CurrencyInfo("DZD", "Algerian Dinar", "DA", "🇩🇿"),
        CurrencyInfo("MAD", "Moroccan Dirham", "MAD", "🇲🇦"),
        CurrencyInfo("TND", "Tunisian Dinar", "DT", "🇹🇳"),
    )

    private val map = all.associateBy { it.code }

    fun getInfo(code: String): CurrencyInfo =
        map[code] ?: CurrencyInfo(code, code, code, "🏳️")

    // Featured currencies shown at top
    val featured = listOf(
        "USD","EUR","GBP","INR","JPY","CAD","AUD","CHF","CNY","SGD",
        "AED","SAR","HKD","KRW","BRL","MXN","RUB","ZAR","TRY",
        "BDT","PKR","LKR","NPR","THB","IDR","MYR","PHP","VND"
    )
}