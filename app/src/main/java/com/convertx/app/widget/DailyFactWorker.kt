package com.convertx.app.widget

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.convertx.app.MainActivity
import java.util.concurrent.TimeUnit

class DailyFactWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        showDailyFact()
        return Result.success()
    }

    private fun showDailyFact() {
        val channelId = "daily_facts"
       val facts = listOf(
            // ── LENGTH ──────────────────────────────────────────────────────────────
            "📏 A light-year is about 9.46 trillion kilometers!",
            "📏 The meter was originally defined as 1/10,000,000 of Earth's circumference.",
            "📏 The Great Wall of China stretches over 21,000 km.",
            "📏 Mount Everest is 8,848.86 meters above sea level.",
            "📏 The Mariana Trench is about 11 km deep — deepest on Earth!",
            "📏 A human hair is about 70 micrometers wide.",
            "📏 The Moon is 384,400 km from Earth on average.",
            "📏 The Sun is 149.6 million km from Earth (1 AU).",
            "📏 1 Nautical Mile = 1,852 meters — used in aviation & shipping.",
            "📏 A parsec is about 3.26 light-years or 30.9 trillion km.",
            "📏 The Amazon River is 6,400 km long.",
            "📏 An Angstrom (Å) = 0.1 nanometer — used to measure atoms!",
            "📏 The circumference of Earth is about 40,075 km.",
            "📏 A football field is 100 yards = 91.44 meters long.",
            "📏 The tallest building (Burj Khalifa) is 828 meters tall.",
            "📏 An inch was originally defined as the width of a man's thumb.",
            "📏 A fathom = 6 feet — used to measure water depth.",
            "📏 The diameter of a human red blood cell is about 8 micrometers.",
            "📏 1 furlong = 201.168 meters — still used in horse racing!",
            "📏 The Nile River is 6,650 km — the world's longest river.",

            // ── WEIGHT ──────────────────────────────────────────────────────────────
            "⚖️ The kilogram was redefined in 2019 using Planck's constant.",
            "⚖️ A blue whale can weigh up to 200,000 kg!",
            "⚖️ The lightest element, hydrogen, weighs 1.008 atomic mass units.",
            "⚖️ 1 carat = 0.2 grams — used for measuring gemstones.",
            "⚖️ A grain of sand weighs about 0.0000647 grams.",
            "⚖️ The human brain weighs about 1.3-1.4 kg.",
            "⚖️ An African elephant can weigh up to 6,000 kg.",
            "⚖️ The International Space Station weighs about 420,000 kg.",
            "⚖️ A stone (UK) = 14 pounds = 6.35 kg.",
            "⚖️ A paperclip weighs about 1 gram.",
            "⚖️ The heaviest animal ever was a blue whale at 190,000 kg.",
            "⚖️ A short ton (US) = 2,000 pounds. A long ton (UK) = 2,240 pounds.",
            "⚖️ The average human body weighs about 70 kg.",
            "⚖️ Gold is measured in troy ounces — 1 troy oz = 31.1 grams.",
            "⚖️ The heaviest object ever weighed was a supertanker at 564,763 tons.",
            "⚖️ A proton weighs 1.67 × 10⁻²⁷ kg.",
            "⚖️ A pound was originally the weight of 7,000 grains of barley.",
            "⚖️ The human heart weighs about 300 grams.",
            "⚖️ 1 tonne = 1,000 kg = 1 metric ton.",
            "⚖️ Feathers and gold: 1 oz of feathers > 1 oz of gold (different systems)!",

            // ── TEMPERATURE ──────────────────────────────────────────────────────────
            "🌡️ Absolute zero is -273.15°C — atoms stop moving completely.",
            "🌡️ The surface of the Sun is about 5,500°C.",
            "🌡️ Lightning can heat air to 30,000°C — 5× hotter than the Sun!",
            "🌡️ Normal human body temp is 37°C / 98.6°F.",
            "🌡️ Water boils at 100°C at sea level but at 70°C on Everest!",
            "🌡️ The coldest temperature ever recorded on Earth was -89.2°C in Antarctica.",
            "🌡️ Venus surface temperature is 465°C — hotter than Mercury!",
            "🌡️ Liquid nitrogen boils at -196°C.",
            "🌡️ The hottest temperature ever in lab was 4 trillion°C (CERN, 2012).",
            "🌡️ Room temperature is typically 20-22°C or 68-72°F.",
            "🌡️ 0 Kelvin = -273.15°C = -459.67°F.",
            "🌡️ The Rankine scale is like Kelvin but using Fahrenheit degrees.",
            "🌡️ Normal fridge temp is 4°C / 39°F.",
            "🌡️ Freezer should be at -18°C / 0°F.",
            "🌡️ 37.5°C or higher is considered a fever.",
            "🌡️ The core of Earth is about 5,100°C.",
            "🌡️ Dry ice sublimates at -78.5°C.",
            "🌡️ Alcohol freezes at -114°C — that's why vodka stays liquid in a freezer!",
            "🌡️ The Sahara Desert can reach 58°C surface temperature.",
            "🌡️ Average global temperature is about 15°C / 59°F.",

            // ── SPEED ────────────────────────────────────────────────────────────────
            "🚀 Light travels at 299,792,458 m/s — nothing goes faster!",
            "🚀 The fastest human (Usain Bolt) ran at 44.72 km/h.",
            "🚀 A cheetah can sprint at 120 km/h — fastest land animal!",
            "🚀 The fastest aircraft (SR-71 Blackbird) flew at 3,530 km/h.",
            "🚀 Sound travels at 343 m/s at 20°C sea level.",
            "🚀 Sound travels 4× faster in water than in air.",
            "🚀 The ISS orbits Earth at 27,600 km/h.",
            "🚀 Earth orbits the Sun at 107,000 km/h.",
            "🚀 A knot = 1 nautical mile per hour = 1.852 km/h.",
            "🚀 The fastest wind gust was 408 km/h on Barrow Island, Australia.",
            "🚀 Escape velocity from Earth = 11.2 km/s.",
            "🚀 The Voyager 1 spacecraft travels at 61,500 km/h.",
            "🚀 A bullet from a rifle travels at about 900-1000 m/s.",
            "🚀 Mach 1 = speed of sound = 1,235 km/h at sea level.",
            "🚀 The fastest train (maglev) reached 603 km/h in Japan.",
            "🚀 A sneeze travels at about 160 km/h.",
            "🚀 The fastest fish (Black Marlin) swims at 130 km/h.",
            "🚀 Formula 1 cars can reach 360 km/h.",
            "🚀 The average walking speed is 5 km/h.",
            "🚀 A falling raindrop falls at about 9 km/h.",

            // ── TIME ─────────────────────────────────────────────────────────────────
            "⏱️ A Planck second = 5.39 × 10⁻⁴⁴ seconds — smallest meaningful time!",
            "⏱️ A day on Venus is longer than its year — 243 Earth days!",
            "⏱️ Earth is about 4.543 billion years old.",
            "⏱️ A nanosecond is 1 billionth of a second.",
            "⏱️ Light travels 30 cm in 1 nanosecond.",
            "⏱️ A microsecond is 1 millionth of a second.",
            "⏱️ A femtosecond is 10⁻¹⁵ seconds — used in laser physics.",
            "⏱️ A Julian year = 365.25 days.",
            "⏱️ A leap year has 366 days to align with Earth's orbit.",
            "⏱️ The universe is about 13.8 billion years old.",
            "⏱️ A fortnight = 14 days — still used in UK and Australia.",
            "⏱️ Mercury completes a year in just 88 Earth days.",
            "⏱️ A sidereal day = 23 hours 56 minutes (Earth's actual rotation).",
            "⏱️ The longest recorded human lifespan was 122 years 164 days.",
            "⏱️ A second was originally defined as 1/86,400 of a solar day.",
            "⏱️ Atomic clocks lose only 1 second every 300 million years!",
            "⏱️ A millisecond = 1/1000 second — a blink takes 150-400 ms.",
            "⏱️ There are 31,536,000 seconds in a year.",
            "⏱️ The Cretaceous period lasted 79 million years.",
            "⏱️ GPS satellites must account for relativity — clocks run faster in orbit!",

            // ── ENERGY ───────────────────────────────────────────────────────────────
            "⚡ A lightning bolt releases about 1-5 billion joules!",
            "⚡ 1 kilowatt-hour = 3,600,000 joules.",
            "⚡ An apple contains about 80 kilocalories of energy.",
            "⚡ The Sun emits 3.8 × 10²⁶ watts of energy per second.",
            "⚡ A nuclear bomb releases about 4.2 × 10¹⁵ joules.",
            "⚡ The human body uses about 2,000 kcal per day.",
            "⚡ 1 BTU = amount of heat to raise 1 lb of water by 1°F.",
            "⚡ A typical AA battery stores about 9,000 joules.",
            "⚡ Burning 1 liter of petrol releases about 34 megajoules.",
            "⚡ The energy in 1 kg of uranium = energy in 3 million kg of coal.",
            "⚡ A 60W bulb uses 60 joules every second.",
            "⚡ The human heart uses about 1 watt of power.",
            "⚡ Solar panels convert 15-22% of sunlight into electricity.",
            "⚡ 1 electronvolt = 1.6 × 10⁻¹⁹ joules — used in particle physics.",
            "⚡ The Hoover Dam generates about 4 billion kWh per year.",
            "⚡ A car engine uses about 75-150 kW of power.",
            "⚡ Wind energy capacity worldwide exceeded 800 GW in 2023.",
            "⚡ 1 therm = 100,000 BTU — used for natural gas billing.",
            "⚡ An Olympic swimmer uses about 700 kcal/hour.",
            "⚡ A bolt of lightning lasts about 0.2 seconds.",

            // ── AREA ─────────────────────────────────────────────────────────────────
            "📐 Russia is 17.1 million km² — largest country on Earth!",
            "📐 Vatican City is 0.44 km² — smallest country in the world!",
            "📐 India is 3.287 million km² — 7th largest country.",
            "📐 1 hectare = 10,000 m² = 2.47 acres.",
            "📐 A football field is about 0.7 hectares or 7,140 m².",
            "📐 The Sahara Desert covers 9.2 million km².",
            "📐 Amazon Rainforest covers about 5.5 million km².",
            "📐 1 acre = 43,560 square feet — originally the area a man could plow in a day.",
            "📐 The Pacific Ocean covers 165.25 million km².",
            "📐 A tennis court is 260.87 m².",
            "📐 Central Park in NYC is about 3.41 km².",
            "📐 1 square mile = 640 acres.",
            "📐 Antarctica covers 14 million km².",
            "📐 Total land area of Earth is about 149 million km².",
            "📐 India has 1 Bigha ≈ 1,337 m² but it varies by state!",
            "📐 A cricket ground is about 1.5 hectares.",
            "📐 Bangladesh loses about 6,000 km² to rivers every year.",
            "📐 The Great Barrier Reef covers 344,400 km².",
            "📐 A standard room is about 12-15 m².",
            "📐 The total surface area of Earth is 510 million km².",

            // ── VOLUME ───────────────────────────────────────────────────────────────
            "🧪 All Earth's oceans hold 1.335 billion km³ of water.",
            "🧪 The human stomach can hold about 1 liter.",
            "🧪 1 US gallon = 3.785 liters. 1 UK gallon = 4.546 liters.",
            "🧪 A standard wine bottle holds 750 mL.",
            "🧪 1 oil barrel = 42 US gallons = 158.987 liters.",
            "🧪 The human body contains about 5 liters of blood.",
            "🧪 Lake Baikal holds 23,615 km³ — 20% of world's fresh water!",
            "🧪 A teaspoon = 5 mL in metric, 4.93 mL in US system.",
            "🧪 The human lung capacity is about 6 liters.",
            "🧪 A bathtub holds about 300 liters of water.",
            "🧪 The Amazon River discharges 209,000 m³/s into the ocean.",
            "🧪 1 cubic meter = 1,000 liters.",
            "🧪 A can of soda is 355 mL (US) or 330 mL (UK/Europe).",
            "🧪 A standard cooking cup = 250 mL in metric system.",
            "🧪 The Pacific Ocean volume is 710 million km³.",
            "🧪 1 fluid ounce (US) = 29.57 mL.",
            "🧪 A 20-liter Jerry can holds about 16 kg of water.",
            "🧪 The bladder holds 400-600 mL when full.",
            "🧪 1 tablespoon = 3 teaspoons = 15 mL.",
            "🧪 A swimming pool (Olympic) holds 2.5 million liters.",

            // ── DATA ─────────────────────────────────────────────────────────────────
            "💾 1 byte = 8 bits — enough for one character.",
            "💾 The first hard drive (1956) stored 5 MB and weighed 1 ton!",
            "💾 The human brain has about 2.5 petabytes of storage capacity.",
            "💾 The internet processes about 2.5 quintillion bytes daily.",
            "💾 A 4K movie is about 50-100 GB uncompressed.",
            "💾 A 3-minute MP3 song is about 3-4 MB.",
            "💾 A kilobyte is 1,000 bytes (decimal) or 1,024 bytes (binary/KiB).",
            "💾 The Library of Congress contains about 15 terabytes of data.",
            "💾 Google processes about 20 petabytes of data daily.",
            "💾 A DNA strand stores about 2.2 petabytes per gram!",
            "💾 Instagram users upload 100 million photos per day.",
            "💾 WhatsApp messages: 100 billion sent daily.",
            "💾 1 Zettabyte = 1 trillion Gigabytes.",
            "💾 The entire global internet traffic in 2022 was about 4.8 zettabytes.",
            "💾 A Blu-ray disc holds 25 GB (single layer) or 50 GB (dual layer).",
            "💾 Your smartphone's SSD stores data on electrons in tiny cells.",
            "💾 A 1TB SSD contains about 1 trillion bytes of storage.",
            "💾 CERN's Large Hadron Collider generates about 1 petabyte of data per second!",
            "💾 A nibble = 4 bits = half a byte.",
            "💾 ASCII uses 7 bits to represent 128 characters.",

            // ── PRESSURE ─────────────────────────────────────────────────────────────
            "🌬️ Standard atmosphere = 101,325 Pascals = 1 atm.",
            "🌬️ Deep sea pressure at Mariana Trench = 1,100 atm = 108 MPa!",
            "🌬️ Blood pressure of 120/80 mmHg is considered normal.",
            "🌬️ Car tires are inflated to about 30-35 PSI.",
            "🌬️ At Everest summit, air pressure is only 337 hPa (1/3 of sea level).",
            "🌬️ A bicycle tire can have 100-120 PSI — much higher than a car!",
            "🌬️ Hyperbaric chambers use 2-3 atm of pressure for treatment.",
            "🌬️ Sound is a pressure wave — music is just air pressure changes!",
            "🌬️ Atmospheric pressure decreases 12 Pa per meter of altitude.",
            "🌬️ 1 bar = 100,000 Pascals — used in meteorology.",
            "🌬️ Blood pressure is measured in mmHg (millimeters of mercury).",
            "🌬️ Diamond is formed at pressures over 45,000 atm!",
            "🌬️ The Earth's inner core has a pressure of 360 GPa.",
            "🌬️ Weather systems: low pressure = rain, high pressure = sunshine.",
            "🌬️ A vacuum is 0 Pascal — no air molecules at all.",
            "🌬️ PSI stands for Pounds per Square Inch.",
            "🌬️ Torr unit is named after Evangelista Torricelli (1608-1647).",
            "🌬️ 1 PSI = 6,894.76 Pascals.",
            "🌬️ Pressure cookers operate at about 15 PSI above atmospheric.",
            "🌬️ The deepest ocean dive by a human was to 332m (1,090 ft) in 2014.",

            // ── POWER ────────────────────────────────────────────────────────────────
            "🔋 The Sun produces 3.8 × 10²⁶ watts of power.",
            "🔋 A human at rest uses about 80 watts.",
            "🔋 A cycling athlete can sustain 400 watts for hours.",
            "🔋 Usain Bolt peaked at about 2,619 watts in his 100m sprint!",
            "🔋 1 horsepower = 745.7 watts — named after the power of a horse.",
            "🔋 A typical car engine outputs 100-200 kW (134-268 hp).",
            "🔋 A nuclear power plant generates about 1 gigawatt.",
            "🔋 World's total electricity generation is about 28,000 TWh/year.",
            "🔋 A microwave oven uses about 1,000-1,500 watts.",
            "🔋 An LED bulb uses 8-10 watts to produce same light as 60W incandescent.",
            "🔋 A laptop uses about 20-50 watts.",
            "🔋 A Tesla electric car motor outputs about 283 kW (380 hp).",
            "🔋 The Three Gorges Dam generates 22.5 GW of power.",
            "🔋 Solar panels generate about 150-370 watts per panel.",
            "🔋 A wind turbine generates 1.5-3 MW on average.",
            "🔋 The human brain uses about 20 watts — very efficient!",
            "🔋 A 1.21 gigawatt power source was needed in Back to the Future!",
            "🔋 Metric horsepower = 735.499 W. Electric horsepower = 746 W.",
            "🔋 India's total power generation capacity is about 400 GW.",
            "🔋 Data centers worldwide consume about 200 TWh of electricity per year.",

            // ── CURRENCY ─────────────────────────────────────────────────────────────
            "💱 Over 180 currencies recognized by the UN.",
            "💱 The US Dollar is the world's reserve currency since 1944.",
            "💱 The British Pound is the world's oldest currency still in use.",
            "💱 The Kuwaiti Dinar is the most valuable currency — 1 KWD ≈ ₹270.",
            "💱 The Japanese Yen is the most traded Asian currency.",
            "💱 Bitcoin reached ₹5 million per coin in 2021!",
            "💱 The Euro is used by 20 of 27 EU countries.",
            "💱 Switzerland's Franc is known for its stability.",
            "💱 India's Rupee symbol ₹ was officially adopted in 2010.",
            "💱 The US prints about $541 million in notes every day.",
            "💱 The rarest currency note is the 1890 $1,000 Grand Watermelon Bill.",
            "💱 Currency exchange rates change every second on weekdays.",
            "💱 The FOREX market trades $7.5 trillion per day!",
            "💱 The Zimbabwean dollar had 100 trillion dollar notes in 2009.",
            "💱 A currency's value depends on inflation, interest rates, and trade.",
            "💱 The IMF recognizes the Chinese Yuan as a reserve currency since 2016.",
            "💱 Cryptocurrency market cap peaked at $3 trillion in 2021.",
            "💱 The first banknote was used in China during the Tang Dynasty (7th century).",
            "💱 Ancient Lydians (modern Turkey) coined the first metal currency around 600 BC.",
            "💱 The USD/INR exchange rate has gone from ₹1 = $1 in 1947 to ₹83+ today.",

            // ── ANGLE ────────────────────────────────────────────────────────────────
            "📐 A full circle = 360° or 2π radians.",
            "📐 The Egyptians used 360° because a year is ~360 days.",
            "📐 1 radian ≈ 57.296° — angle where arc = radius.",
            "📐 Earth is tilted at 23.5° — this causes seasons!",
            "📐 A right angle is exactly 90° or π/2 radians.",
            "📐 A straight angle is 180° or π radians.",
            "📐 GPS needs angles precise to milliarcseconds for accuracy.",
            "📐 The slope of a 45° hill means you go 1m horizontal per 1m vertical.",
            "📐 Gradians divide a circle into 400 parts — used in surveying.",
            "📐 The tilt of Saturn's rings is about 26.7° to its orbit.",
            "📐 Ancient Greek Eratosthenes measured Earth's circumference using angles!",
            "📐 A minute of arc = 1/60 degree. An arcsecond = 1/3600 degree.",
            "📐 The sun and moon appear the same size from Earth (same angular diameter).",
            "📐 A milliradian is used by military for precision targeting.",
            "📐 The steepest public road has a 35° incline (Baldwin Street, NZ).",
            "📐 Architects use degrees to plan roof pitches — 30-40° is standard.",
            "📐 A binary degree divides a circle into 256 parts — used in computing.",
            "📐 The Great Pyramid's sides align to true north within 0.05°!",
            "📐 Sound waves bend (diffract) around corners — it's angle-dependent.",
            "📐 Guitar fret spacing uses equal temperament — logarithmic angle ratios!",

            // ── COOKING ──────────────────────────────────────────────────────────────
            "🍳 A metric tablespoon = 15 mL, US = 14.79 mL.",
            "🍳 A 'pinch' is officially about 0.308 mL of ingredient.",
            "🍳 Japanese cups are 200 mL — smaller than US (240 mL)!",
            "🍳 A 'smidge' = 1/32 teaspoon = 0.154 mL.",
            "🍳 The recipe 'a dash' = 0.616 mL or 1/8 teaspoon.",
            "🍳 Professional chefs use weight (grams) not volume for accuracy.",
            "🍳 1 UK fluid ounce = 28.41 mL vs US = 29.57 mL — slightly different!",
            "🍳 A stick of US butter = 113 grams = 1/2 cup = 8 tablespoons.",
            "🍳 Australian tablespoon = 20 mL — bigger than most others!",
            "🍳 1 cup of flour weighs about 125g, 1 cup of sugar about 200g.",
            "🍳 Cooking at high altitude: water boils lower, need to adjust recipes.",
            "🍳 The maillard reaction starts at 140-165°C — that's how food browns!",
            "🍳 A 'drop' in recipes = about 0.051 mL.",
            "🍳 1 US cup = 8 US fluid ounces = 16 US tablespoons.",
            "🍳 European recipes often use grams — more precise than cups!",
            "🍳 A 'jigger' (bartending) = 1.5 US fl oz = 44.36 mL.",
            "🍳 1 Canadian cup = 250 mL (metric) — same as metric cup.",
            "🍳 Bread needs exact measurements — baking is chemistry!",
            "🍳 1 liter of water = 1 kilogram — easy to remember!",
            "🍳 Indian recipes often use 'katori' (bowl) as measurement — about 150 mL.",

            // ── NUMBER SYSTEMS ───────────────────────────────────────────────────────
            "🔢 Computers use binary (0s and 1s) at their core.",
            "🔢 Colors on screens are coded in hexadecimal — #FF0000 is red!",
            "🔢 Babylonians used base-60 — that's why 60 seconds, 60 minutes!",
            "🔢 Octal (base-8) was used in early computing before hex.",
            "🔢 1 hex digit = 4 binary bits — makes binary easier to read.",
            "🔢 ASCII: 'A' = decimal 65 = hex 41 = binary 01000001.",
            "🔢 IPv4 addresses are 32 bits — that's 4 billion possible addresses.",
            "🔢 IPv6 uses 128 bits = 340 undecillion possible addresses!",
            "🔢 The number 255 in hex is FF — max value of 8 bits.",
            "🔢 Mayan civilization used base-20 number system.",
            "🔢 Base-64 encoding is used to send binary data as text in emails.",
            "🔢 All data in computers is ultimately 0s and 1s — even videos!",
            "🔢 A 32-bit integer can hold numbers from -2 billion to +2 billion.",
            "🔢 Unicode uses hex codes — the Indian Rupee ₹ is U+20B9.",
            "🔢 SHA-256 produces a 256-bit hash number.",
            "🔢 The number Pi (π) in hex starts with 3.243F6A8885...",
            "🔢 Error detection codes (like CRC) use mathematical properties of bases.",
            "🔢 Memory addresses in 64-bit computers are in hexadecimal.",
            "🔢 QR codes use Reed-Solomon error correction — based on modular arithmetic.",
            "🔢 The word 'digit' comes from Latin 'digitus' meaning finger!",

            // ── FORCE ────────────────────────────────────────────────────────────────
            "💪 Rocket engines can produce 35 million Newtons of thrust!",
            "💪 1 kgf = 9.80665 N — the weight of 1 kg mass on Earth.",
            "💪 The strongest bite force is the Nile Crocodile at 22,000 N!",
            "💪 A human punch typically delivers 2,500-5,000 N of force.",
            "💪 The weakest known force is gravity — yet it holds galaxies together!",
            "💪 A dyne = 10⁻⁵ Newtons — used in CGS system.",
            "💪 Spider silk can withstand 1.75 GPa of stress — stronger than steel!",
            "💪 Newton's 3rd law: every action has equal and opposite reaction.",
            "💪 A 100 km/h car crash generates forces of 20-50 g on passengers.",
            "💪 The ISS uses tiny thrusters (0.9 N each) to adjust its orbit.",
            "💪 Professional boxers punch with about 4,000-5,000 N of force.",
            "💪 Ants can carry 50× their own body weight!",
            "💪 The strongest material (graphene) has tensile strength of 130 GPa.",
            "💪 Earth's gravitational pull = 9.81 N per kg.",
            "💪 A poundal = 0.138 N — force to accelerate 1 pound at 1 ft/s².",
            "💪 Black holes have gravity so strong that light cannot escape!",
            "💪 The Saturn V rocket had 35 million Newtons of thrust at liftoff.",
            "💪 Human bone can withstand 170 MPa of compressive stress.",
            "💪 Tectonic plates push against each other with 1 billion Newtons!",
            "💪 Magnets can produce repulsive/attractive forces without contact.",

            // ── TORQUE ───────────────────────────────────────────────────────────────
            "🔧 Torque is rotational force — like tightening a bolt.",
            "🔧 Car engines produce 150-500 N·m of torque.",
            "🔧 Electric motors have maximum torque at 0 RPM — instant acceleration!",
            "🔧 The Tesla Model S Plaid produces 1,420 N·m of torque!",
            "🔧 A standard wrench creates 20-50 N·m on a regular bolt.",
            "🔧 Torque = Force × Distance from pivot point.",
            "🔧 A longer wrench handle creates more torque with same force.",
            "🔧 Torque converters in automatic cars multiply engine torque by 2-3×.",
            "🔧 1 ft·lbf = 1.355 N·m.",
            "🔧 Formula 1 engines produce about 400 N·m at 15,000 RPM.",
            "🔧 Door hinges experience torque every time you open a door.",
            "🔧 Torque wrenches ensure bolts aren't over or under tightened.",
            "🔧 Earth's tidal forces create torque that slows Earth's rotation.",
            "🔧 A screwdriver creates torque — a bigger handle = more torque.",
            "🔧 Helicopter rotor torque is why they need a tail rotor!",
            "🔧 1 N·m = 1 Joule — torque and energy have same units but different meanings.",
            "🔧 Wind turbines operate at torques of several million N·m.",
            "🔧 Wrist watch springs store about 0.001 N·m of torque.",
            "🔧 Spacecraft attitude control uses magnetic torque rods.",
            "🔧 The word 'torque' comes from Latin 'torquere' meaning to twist.",

            // ── FUEL ECONOMY ─────────────────────────────────────────────────────────
            "⛽ Average car efficiency is about 30 mpg (US) or 12.7 km/L.",
            "⛽ Electric vehicles consume about 15-20 kWh per 100 km.",
            "⛽ A Boeing 747 burns about 4 liters of fuel every second!",
            "⛽ A scooter can do 40-50 km/L — very fuel efficient!",
            "⛽ L/100km is used in Europe; mpg is used in the USA and UK.",
            "⛽ A lower L/100km number = more efficient (inverse relationship).",
            "⛽ Hybrid cars average about 20-25 km/L.",
            "⛽ Trucks get only about 3-5 km/L due to weight.",
            "⛽ The most fuel-efficient production car is Toyota Prius at 27+ km/L.",
            "⛽ A ship uses about 0.0003 L per tonne-km — most efficient transport!",
            "⛽ Formula 1 cars get about 3 km/L at racing speeds.",
            "⛽ Driving at 120 km/h uses 30% more fuel than 100 km/h.",
            "⛽ Cold engines use more fuel — efficiency improves when warm.",
            "⛽ Correct tire pressure can improve fuel economy by 3%.",
            "⛽ 1 US mpg = 0.4251 km/L. 1 UK mpg = 0.3541 km/L.",
            "⛽ Air conditioning reduces fuel efficiency by 5-25%.",
            "⛽ Aerodynamic drag doubles with speed — big impact on fuel use.",
            "⛽ Walking is about 7-8 km per 100 kcal — most efficient of all!",
            "⛽ India mandates CAFE (Corporate Average Fuel Economy) standards for cars.",
            "⛽ Hydrogen fuel cell cars emit only water and can do 100+ km/kg H₂.",

            // ── FREQUENCY ────────────────────────────────────────────────────────────
            "〰️ Human hearing range: 20 Hz to 20,000 Hz.",
            "〰️ A dog can hear up to 65,000 Hz — nearly 3× humans!",
            "〰️ Middle C on piano = 261.63 Hz.",
            "〰️ FM radio uses 87.5-108 MHz frequencies.",
            "〰️ WiFi operates at 2.4 GHz or 5 GHz.",
            "〰️ 5G networks use frequencies up to 100 GHz.",
            "〰️ The human heart beats at 1-1.5 Hz at rest.",
            "〰️ AC power in India/UK = 50 Hz. USA/Canada = 60 Hz.",
            "〰️ Light is electromagnetic radiation from 430-750 THz (visible spectrum).",
            "〰️ X-rays have frequencies of 3 × 10¹⁶ to 3 × 10¹⁹ Hz.",
            "〰️ GPS satellites transmit at 1.575 GHz.",
            "〰️ Ultrasound (medical) uses 2-18 MHz.",
            "〰️ A hummingbird flaps wings at 50-80 Hz.",
            "〰️ AM radio uses 535-1705 kHz.",
            "〰️ Brain waves: Delta (0.5-4 Hz), Alpha (8-13 Hz), Beta (14-30 Hz).",
            "〰️ Earthquakes produce seismic waves at 0.01-10 Hz.",
            "〰️ Bats echolocate using 20,000-100,000 Hz.",
            "〰️ MRI machines use radio frequencies of 42-300 MHz.",
            "〰️ A tuning fork for A note vibrates at exactly 440 Hz.",
            "〰️ Gamma rays have the highest frequency — above 10¹⁹ Hz.",

            // ── CLOTHING ─────────────────────────────────────────────────────────────
            "👕 Clothing sizes vary dramatically between US, EU, UK, and Asia.",
            "👕 An XL in US might be XXL or XXXL in Asian sizing!",
            "👕 European sizes for women add ~32 to US size (US 8 = EU 40).",
            "👕 Japanese clothing sizes are typically 2 sizes smaller than US.",
            "👕 UK shoe sizes are 1 size smaller than US men's sizes.",
            "👕 Italian sizes use unique numbering — a Size 44 shirt ≠ EU 44 pants!",
            "👕 Kids shoe sizes in EU are based on foot length in Paris points (2/3 cm).",
            "👕 Bra cup sizes differ between US/UK and European systems.",
            "👕 The global fashion industry is worth $2.5 trillion annually.",
            "👕 Standard mannequin size is US size 2 or European 32.",
            "👕 The average woman's shoe size in US is 8.5.",
            "👕 French clothing sizes add 32 to US women's (US 6 = FR 38).",
            "👕 Chinese shoe sizing uses millimeters (245 = 24.5 cm foot length).",
            "👕 H&M, Zara, and other fast fashion brands have inconsistent sizing.",
            "👕 Measuring your chest, waist, and hips in cm gives most accurate size.",
            "👕 Korean sizing (55/66/77) is based on chest circumference in cm.",
            "👕 A UK Size 12 = US Size 8 = EU Size 40 for women's clothing.",
            "👕 Suit sizes in US are chest measurement in inches.",
            "👕 The standard men's dress shirt neck size range is 14.5\" to 17.5\".",
            "👕 Online shopping made size conversion tools essential!",

            // ── GENERAL SCIENCE ──────────────────────────────────────────────────────
            "🔬 The width of a human DNA strand is about 2 nanometers.",
            "🔬 There are more atoms in a glass of water than glasses of water in the ocean.",
            "🔬 A mole of anything = 6.022 × 10²³ particles.",
            "🔬 The observable universe is about 93 billion light-years in diameter.",
            "🔬 Humans share 60% of DNA with a banana.",
            "🔬 The largest known star (UY Scuti) is 1,700× the Sun's radius.",
            "🔬 A neutron star packs 1.4 solar masses into 20 km diameter!",
            "🔬 Quantum particles can be in two places at once — superposition.",
            "🔬 The ISS travels 7.7 km/s — completes one orbit every 90 minutes.",
            "🔬 Light from the Sun takes 8 minutes 20 seconds to reach Earth.",
            "🔬 The speed of electricity in a wire is about 70% the speed of light.",
            "🔬 A human body has about 37 trillion cells.",
            "🔬 Water expands 9% when it freezes — that's why pipes burst!",
            "🔬 Diamond and graphite are both pure carbon — just arranged differently.",
            "🔬 Gold is so malleable that 1 gram can be beaten into 1 m² of sheet.",
            "🔬 The Great Wall of China is NOT visible from space with the naked eye.",
            "🔬 More people have been to the Moon than to the deepest ocean trench.",
            "🔬 A day on Mars is 24 hours 37 minutes — very close to Earth's!",
            "🔬 The total weight of all ants on Earth equals the weight of all humans.",
            "🔬 Honey never spoils — 3,000-year-old honey was found in Egyptian tombs!",

            // ── INDIA SPECIFIC ───────────────────────────────────────────────────────
            "🇮🇳 India's coastline is 7,516 km long.",
            "🇮🇳 The distance from Kashmir to Kanyakumari is about 3,214 km.",
            "🇮🇳 Rajasthan is India's largest state by area — 342,239 km².",
            "🇮🇳 1 Indian Bigha varies: In UP it's 2,500 m², in Bengal it's 1,337 m²!",
            "🇮🇳 The Ganges River is 2,525 km long.",
            "🇮🇳 India is the 7th largest country by area — 3.287 million km².",
            "🇮🇳 Mumbai to Delhi by road is about 1,400 km.",
            "🇮🇳 The Indian Railways covers 67,956 km of track.",
            "🇮🇳 India produces 1.5 million tonnes of turmeric annually — 80% of world supply.",
            "🇮🇳 The Indian Navy patrols 2 million km² of ocean.",
            "🇮🇳 India's tallest building (Palais Royale) is 320 meters.",
            "🇮🇳 The temperature in Rajasthan can reach 50°C in summer.",
            "🇮🇳 Cherrapunji receives 11,777 mm of rainfall annually!",
            "🇮🇳 Leh (Ladakh) is at 3,524 meters above sea level.",
            "🇮🇳 India consumes 1.5 billion liters of milk daily.",
            "🇮🇳 The 2 rupee coin weighs exactly 6 grams.",
            "🇮🇳 India has 1.4 billion population — 17.5% of world's total.",
            "🇮🇳 The Indian IT industry generates $227 billion in revenue.",
            "🇮🇳 India has 100+ nuclear power plants and produces 7 GW of nuclear energy.",
            "🇮🇳 The tallest statue (Statue of Unity) is 182 meters tall — in Gujarat!",

            // ── TECHNOLOGY ───────────────────────────────────────────────────────────
            "💻 Moore's Law: transistor count doubles every 2 years.",
            "💻 Modern CPUs have over 50 billion transistors on 5nm chips.",
            "💻 The first iPhone screen was 3.5 inches — now phones reach 7 inches.",
            "💻 A modern GPU has 80+ billion transistors.",
            "💻 The fastest supercomputer (Frontier) runs at 1.1 exaflops.",
            "💻 A single Google search uses about 0.3 wh of energy.",
            "💻 The world's data doubles every 2 years.",
            "💻 Internet download speed has grown from 56 Kbps (1996) to 1 Gbps+ (2024).",
            "💻 A 1980 computer with 64 KB RAM vs today's 64 GB = 1 million× increase!",
            "💻 Quantum computers use qubits — can be 0 AND 1 simultaneously.",
            "💻 The first hard drive (IBM 350) cost $10,000/MB in 1956.",
            "💻 Today you can buy 1 TB storage for ₹4,000 — 100 billion× cheaper!",
            "💻 SpaceX's Starlink uses laser links between satellites at nearly light speed.",
            "💻 ChatGPT was trained on 45 terabytes of text data.",
            "💻 5G can theoretically deliver 20 Gbps download speeds.",
            "💻 A modern smartphone has more computing power than all of NASA in 1969.",
            "💻 The longest cable in the world (SEA-ME-WE 3) is 39,000 km long!",
            "💻 Bluetooth is named after Harald Bluetooth, a 10th century Viking king.",
            "💻 WiFi range in 2.4 GHz is about 70m indoors, 250m outdoors.",
            "💻 The first website went live on August 6, 1991.",

            // ── SPACE ────────────────────────────────────────────────────────────────
            "🌌 The Milky Way galaxy is 100,000 light-years across.",
            "🌌 There are more stars in the universe than grains of sand on Earth.",
            "🌌 The nearest star (Proxima Centauri) is 4.24 light-years away.",
            "🌌 Jupiter's Great Red Spot is larger than Earth!",
            "🌌 Saturn's rings are about 20 meters thick but 280,000 km wide.",
            "🌌 It takes light 2.5 million years to reach us from Andromeda Galaxy.",
            "🌌 A teaspoon of neutron star material weighs 10 million tonnes.",
            "🌌 The universe is estimated to be 93 billion light-years in diameter.",
            "🌌 Mars has a canyon (Valles Marineris) 4,000 km long and 7 km deep!",
            "🌌 Pluto's diameter is 2,377 km — smaller than Russia (9,000 km wide)!",
            "🌌 The Sun contains 99.86% of all mass in our solar system.",
            "🌌 If Earth were the size of a golf ball, the Sun would be 4.5m across.",
            "🌌 Black holes can be smaller than an atom yet weigh millions of suns.",
            "🌌 The Andromeda galaxy is approaching us at 110 km/s!",
            "🌌 A day on Jupiter is only 9 hours 55 minutes.",
            "🌌 Neptune's winds reach 2,100 km/h — strongest in the solar system.",
            "🌌 1 light-year = 9.461 × 10¹² km = 63,241 AU.",
            "🌌 The moon moves 3.8 cm further from Earth every year.",
            "🌌 Venus spins backwards compared to most planets.",
            "🌌 The cosmic microwave background temperature is 2.73 Kelvin.",

            // ── BIOLOGY & HEALTH ────────────────────────────────────────────────────
            "🧬 The human genome contains 3 billion base pairs.",
            "🧬 DNA in a single cell, uncoiled, would stretch 2 meters.",
            "🧬 The human body has about 37 trillion cells.",
            "🧬 Red blood cells are 6-8 micrometers in diameter.",
            "🧬 The human eye can detect a candle flame from 48 km away!",
            "🧬 The average heart beats 70 times per minute = 2.5 billion times in a lifetime.",
            "🧬 The small intestine is about 6-7 meters long.",
            "🧬 Sound louder than 85 dB can damage hearing over time.",
            "🧬 The human eye can distinguish about 10 million different colors.",
            "🧬 Bones are 5× stronger than steel of the same weight!",
            "🧬 The shortest bone in the body (stapes in ear) is 3mm.",
            "🧬 Human lungs have a surface area of about 70 m² — the size of a room!",
            "🧬 The fastest nerve impulse travels at 120 m/s.",
            "🧬 1 teaspoon of blood has 25 billion red blood cells.",
            "🧬 The human body is about 60% water by weight.",
            "🧬 Fingernails grow about 3.5 mm per month.",
            "🧬 The strongest muscle relative to size is the masseter (jaw muscle).",
            "🧬 Light from screens has wavelengths of 400-700 nanometers.",
            "🧬 Normal breathing rate is 12-20 breaths per minute.",
            "🧬 The average human contains enough carbon to make 900 pencils!",

            // ── HISTORY OF MEASUREMENT ──────────────────────────────────────────────
            "📜 The metric system was created during the French Revolution in 1790.",
            "📜 Ancient Egyptians used the cubit — distance from elbow to fingertip.",
            "📜 The foot was literally based on the size of a king's foot!",
            "📜 The yard was defined as the distance from King Henry I's nose to his thumb.",
            "📜 In 1959, the international inch was standardized as exactly 25.4 mm.",
            "📜 The kilogram was defined by a platinum-iridium cylinder until 2019.",
            "📜 The liter was originally the volume of 1 kg of water.",
            "📜 The second was originally defined as 1/86,400 of a mean solar day.",
            "📜 The Babylonians used base-60 for angles — we still use 360° today!",
            "📜 Ancient Romans used Roman numerals — no zero, no fractions!",
            "📜 The mile comes from 'mille passuum' — Latin for 1,000 paces.",
            "📜 India used the 'tola' (11.7g) and 'ser' (0.93 kg) until metrication.",
            "📜 The acre was the amount of land one man with one ox could plow in a day.",
            "📜 Charles II standardized the yard using a metal rod in 1668.",
            "📜 The Paris Meridian was used to define the original meter in 1793.",
            "📜 The US refused to go metric — it's one of only 3 countries using imperial!",
            "📜 SI system has only 7 base units — all other units derive from these.",
            "📜 The candela (cd) measures luminous intensity — one of the 7 base SI units.",
            "📜 Ancient India used 'angul' (finger width) and 'hasta' (hand span).",
            "📜 The 1999 Mars Climate Orbiter crashed because of metric-imperial confusion!",
        )

        val todayFact = facts[(System.currentTimeMillis() / 86400000).toInt() % facts.size]

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Unit Facts",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "A fun unit conversion fact every day"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⚡ ConvertX Daily Fact")
            .setContentText(todayFact)
            .setStyle(NotificationCompat.BigTextStyle().bigText(todayFact))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(42, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyFactWorker>(
                24, TimeUnit.HOURS
            ).setInitialDelay(
                // Show at 10 AM
                calculateDelayToNextTenAM(),
                TimeUnit.MILLISECONDS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "daily_fact",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        private fun calculateDelayToNextTenAM(): Long {
            val now = java.util.Calendar.getInstance()
            val tenAM = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 10)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }
            if (now.after(tenAM)) {
                tenAM.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            return tenAM.timeInMillis - now.timeInMillis
        }
    }
}