package ir.mahan.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

data class Question(val category: String, val text: String, val options: List<String>, val answer: Int, val level: String = "متوسط")

private val bank = listOf(
 Question("دانش عمومی","پایتخت کشور ژاپن کدام شهر است؟", listOf("سئول","توکیو","پکن","بانکوک"),1),
 Question("دانش عمومی","بزرگ‌ترین اقیانوس جهان کدام است؟", listOf("اطلس","هند","آرام","منجمد شمالی"),2),
 Question("دانش عمومی","واحد پول رسمی بریتانیا چیست؟", listOf("یورو","پوند","فرانک","دلار"),1),
 Question("دانش عمومی","کدام کشور به شکل چکمه شناخته می‌شود؟", listOf("یونان","اسپانیا","ایتالیا","پرتغال"),2),
 Question("دانش عمومی","سازمان ملل متحد در چه سالی تأسیس شد؟", listOf("۱۹۱۹","۱۹۳۹","۱۹۴۵","۱۹۵۵"),2),
 Question("دانش عمومی","بلندترین کوه جهان کدام است؟", listOf("دماوند","کی۲","اورست","آلپ"),2),
 Question("دانش عمومی","پایتخت استرالیا کدام است؟", listOf("سیدنی","ملبورن","کانبرا","پرت"),2),
 Question("دانش عمومی","کدام دریاچه میان ایران و کشورهای همسایه قرار دارد؟", listOf("ارومیه","خزر","وان","بایکال"),1),
 Question("دانش عمومی","قارهٔ آفریقا چند کشور مستقل دارد؟", listOf("۴۲","۴۸","۵۴","۶۱"),2),
 Question("دانش عمومی","واحد اندازه‌گیری شدت جریان برق چیست؟", listOf("ولت","وات","آمپر","اهم"),2),
 Question("دانش عمومی","پایتخت کانادا کدام است؟", listOf("تورنتو","اتاوا","ونکوور","مونترآل"),1),
 Question("دانش عمومی","کدام فلز در دمای اتاق مایع است؟", listOf("آهن","جیوه","مس","آلومینیوم"),1),
 Question("دانش عمومی","کدام کشور بیشترین جمعیت را دارد؟", listOf("هند","روسیه","کانادا","ژاپن"),0),
 Question("دانش عمومی","زبان رسمی برزیل چیست؟", listOf("اسپانیایی","پرتغالی","فرانسوی","انگلیسی"),1),
 Question("دانش عمومی","کدام سیاره به سیارهٔ سرخ معروف است؟", listOf("زهره","مریخ","مشتری","عطارد"),1),
 Question("دانش عمومی","پایتخت مصر کدام شهر است؟", listOf("اسکندریه","قاهره","جیزه","اقصر"),1),
 Question("دانش عمومی","کدام قاره کوچک‌ترین قاره است؟", listOf("اروپا","استرالیا","آمریکای جنوبی","جنوبگان"),1),
 Question("دانش عمومی","نماد شیمیایی طلا چیست؟", listOf("Ag","Fe","Au","Gd"),2),
 Question("دانش عمومی","کدام کشور میزبان برج ایفل است؟", listOf("بلژیک","فرانسه","اتریش","سوئیس"),1),
 Question("دانش عمومی","روز جهانی زمین معمولاً چه تاریخی است؟", listOf("۲۲ آوریل","۵ ژوئن","۱ مه","۱۰ دسامبر"),0),

 Question("علوم","فرمول شیمیایی آب چیست؟", listOf("CO₂","H₂O","O₂","NaCl"),1),
 Question("علوم","کدام اندام خون را در بدن پمپ می‌کند؟", listOf("ریه","کبد","قلب","کلیه"),2),
 Question("علوم","گیاهان در فتوسنتز کدام گاز را جذب می‌کنند؟", listOf("اکسیژن","نیتروژن","کربن‌دی‌اکسید","هیدروژن"),2),
 Question("علوم","سرعت نور در خلأ تقریباً چقدر است؟", listOf("۳۰۰ هزار کیلومتر بر ثانیه","۳۰ هزار","۳ هزار","۳ میلیون"),0,"سخت"),
 Question("علوم","کدام سیاره بزرگ‌ترین سیارهٔ منظومهٔ شمسی است؟", listOf("زمین","زحل","مشتری","نپتون"),2),
 Question("علوم","مرکز اتم از چه ذراتی تشکیل شده است؟", listOf("الکترون و فوتون","پروتون و نوترون","یون و مولکول","فقط الکترون"),1),
 Question("علوم","کدام بخش سلول بیشتر مواد ژنتیکی را در خود دارد؟", listOf("هسته","غشا","سیتوپلاسم","دیواره"),0),
 Question("علوم","در سطح دریا آب خالص در چه دمایی می‌جوشد؟", listOf("۰","۵۰","۱۰۰","۱۵۰ درجهٔ سانتی‌گراد"),2),
 Question("علوم","کدام نیرو اجسام را به سوی زمین می‌کشد؟", listOf("اصطکاک","گرانش","مغناطیس","شناوری"),1),
 Question("علوم","کدام ویتامین با نور خورشید در پوست ساخته می‌شود؟", listOf("A","B12","C","D"),3),
 Question("علوم","واحد اندازه‌گیری نیرو چیست؟", listOf("ژول","نیوتن","پاسکال","وات"),1),
 Question("علوم","کدام عضو بدن وظیفهٔ اصلی تبادل گازها را دارد؟", listOf("معده","ریه","طحال","لوزالمعده"),1),
 Question("علوم","سنگواره‌ها بیشتر در چه نوع سنگی یافت می‌شوند؟", listOf("آذرین","دگرگونی","رسوبی","آتشفشانی"),2),
 Question("علوم","کدام ماده رسانای خوب جریان برق است؟", listOf("لاستیک","چوب خشک","مس","شیشه"),2),
 Question("علوم","کدام لایهٔ جو بیشتر پدیده‌های آب‌وهوایی در آن رخ می‌دهد؟", listOf("تروپوسفر","استراتوسفر","مزوسفر","ترموسفر"),0),
 Question("علوم","تبدیل مایع به گاز از سطح مایع چه نام دارد؟", listOf("انجماد","تبخیر","میعان","تصعید"),1),
 Question("علوم","کدام اندامک محل اصلی تولید انرژی در سلول است؟", listOf("ریبوزوم","میتوکندری","واکوئل","گلژی"),1),
 Question("علوم","عدد اتمی نشان‌دهندهٔ تعداد کدام ذره است؟", listOf("نوترون","پروتون","الکترون‌های لایهٔ آخر","مولکول"),1),
 Question("علوم","کدام جانور دوزیست است؟", listOf("قورباغه","مار","کبوتر","گربه"),0),
 Question("علوم","کدام موج برای دیدن استخوان‌ها در تصویربرداری پزشکی کاربرد دارد؟", listOf("رادیویی","مادون قرمز","پرتو ایکس","صوتی"),2),

 Question("تاریخ و جغرافیا","تخت جمشید در نزدیکی کدام شهر امروزی قرار دارد؟", listOf("شیراز","اصفهان","کرمان","یزد"),0),
 Question("تاریخ و جغرافیا","رود نیل در کدام قاره جریان دارد؟", listOf("آسیا","آفریقا","اروپا","آمریکای جنوبی"),1),
 Question("تاریخ و جغرافیا","پایتخت امپراتوری هخامنشی در دورهٔ داریوش کدام بود؟", listOf("شوش","پاسارگاد","تخت جمشید","همدان"),2),
 Question("تاریخ و جغرافیا","بزرگ‌ترین کشور جهان از نظر مساحت کدام است؟", listOf("چین","کانادا","روسیه","آمریکا"),2),
 Question("تاریخ و جغرافیا","خط استوا زمین را به کدام دو نیمکره تقسیم می‌کند؟", listOf("شرقی و غربی","شمالی و جنوبی","خشکی و آبی","گرم و سرد"),1),
 Question("تاریخ و جغرافیا","کوه دماوند در کدام رشته‌کوه قرار دارد؟", listOf("زاگرس","البرز","هیمالیا","کپه‌داغ"),1),
 Question("تاریخ و جغرافیا","تمدن باستانی بین‌النهرین میان کدام دو رود شکل گرفت؟", listOf("نیل و اردن","دجله و فرات","سند و گنگ","دانوب و راین"),1),
 Question("تاریخ و جغرافیا","قارهٔ آمریکای جنوبی در بیشتر بخش‌ها در کدام نیمکره است؟", listOf("شمالی","جنوبی","شرقی","قطبی"),1),
 Question("تاریخ و جغرافیا","پایتخت افغانستان کدام شهر است؟", listOf("هرات","قندهار","کابل","مزارشریف"),2),
 Question("تاریخ و جغرافیا","کدام اقیانوس میان آفریقا و استرالیا قرار دارد؟", listOf("آرام","هند","اطلس","منجمد جنوبی"),1),
 Question("تاریخ و جغرافیا","شهر باستانی شوش در کدام استان ایران قرار دارد؟", listOf("فارس","خوزستان","کرمان","لرستان"),1),
 Question("تاریخ و جغرافیا","کدام تنگه دریای سرخ را به خلیج عدن متصل می‌کند؟", listOf("هرمز","باب‌المندب","مالاکا","بسفر"),1),
 Question("تاریخ و جغرافیا","پایتخت ترکیه کدام است؟", listOf("استانبول","ازمیر","آنکارا","آنتالیا"),2),
 Question("تاریخ و جغرافیا","کدام کشور با ایران مرز زمینی دارد؟", listOf("ارمنستان","یونان","مصر","سریلانکا"),0),
 Question("تاریخ و جغرافیا","کدام بیابان در شمال آفریقا قرار دارد؟", listOf("گبی","آتاکاما","صحرا","موهاوی"),2),
 Question("تاریخ و جغرافیا","انقلاب صنعتی نخست در کدام کشور آغاز شد؟", listOf("فرانسه","بریتانیا","آلمان","ایتالیا"),1),
 Question("تاریخ و جغرافیا","کدام شهر به شهر کانال‌ها معروف است؟", listOf("ونیز","مادرید","پراگ","برلین"),0),
 Question("تاریخ و جغرافیا","پایتخت عراق کدام است؟", listOf("بصره","موصل","بغداد","نجف"),2),
 Question("تاریخ و جغرافیا","کدام دریاچه در مرز ایران و جمهوری آذربایجان قرار دارد؟", listOf("خزر","ارومیه","مهارلو","زریوار"),0),
 Question("تاریخ و جغرافیا","قارهٔ اروپا از نظر مساحت در میان قاره‌ها تقریباً چه جایگاهی دارد؟", listOf("بزرگ‌ترین","دومین","یکی از کوچک‌ترین‌ها","سومین"),2),

 Question("ورزش","هر تیم فوتبال در شروع بازی چند بازیکن در زمین دارد؟", listOf("۹","۱۰","۱۱","۱۲"),2),
 Question("ورزش","مسابقهٔ فوتبال معمولی چند دقیقه زمان قانونی دارد؟", listOf("۶۰","۷۰","۸۰","۹۰"),3),
 Question("ورزش","در بسکتبال هر پرتاب آزاد چند امتیاز دارد؟", listOf("۱","۲","۳","۴"),0),
 Question("ورزش","بازی والیبال معمولاً با چند بازیکن در هر تیم داخل زمین انجام می‌شود؟", listOf("۵","۶","۷","۸"),1),
 Question("ورزش","هر چند سال یک‌بار بازی‌های المپیک تابستانی برگزار می‌شود؟", listOf("۲","۳","۴","۵"),2),
 Question("ورزش","در تنیس، امتیاز صفر چه نام دارد؟", listOf("Love","Ace","Deuce","Set"),0),
 Question("ورزش","مسافت رسمی ماراتن تقریباً چند کیلومتر است؟", listOf("۲۱٫۱","۳۰","۴۲٫۲","۵۰"),2),
 Question("ورزش","در فوتبال، کارت قرمز چه معنایی دارد؟", listOf("اخطار","تعویض اجباری","اخراج بازیکن","پایان نیمه"),2),
 Question("ورزش","کدام ورزش با راکت و توپ زرد روی زمین مخصوص انجام می‌شود؟", listOf("هندبال","تنیس","راگبی","بوکس"),1),
 Question("ورزش","در شطرنج کدام مهره می‌تواند به شکل L حرکت کند؟", listOf("فیل","رخ","اسب","وزیر"),2),
 Question("ورزش","در مسابقهٔ شنا، سبک پروانه جزو کدام ورزش است؟", listOf("دوومیدانی","شنا","ژیمناستیک","قایقرانی"),1),
 Question("ورزش","در والیبال، هر تیم برای لمس توپ پیش از فرستادن آن حداکثر چند ضربه دارد؟", listOf("۲","۳","۴","۵"),1),
 Question("ورزش","کدام کشور زادگاه ورزش جودو است؟", listOf("چین","ژاپن","کرهٔ جنوبی","تایلند"),1),
 Question("ورزش","در بسکتبال، پرتاب از پشت خط سه‌امتیازی چند امتیاز دارد؟", listOf("۱","۲","۳","۴"),2),
 Question("ورزش","در فوتبال، منطقهٔ جریمه دروازه‌بان را با چه نامی می‌شناسند؟", listOf("محوطهٔ شش‌قدم","محوطهٔ هجده‌قدم","نیم‌دایره","خط میانی"),1),
 Question("ورزش","کدام مسابقهٔ دوچرخه‌سواری معروف در فرانسه برگزار می‌شود؟", listOf("ویمبلدون","تور دو فرانس","سوپربول","رولان گاروس"),1),
 Question("ورزش","در بیسبال، هر تیم در زمین چند بازیکن دارد؟", listOf("۷","۸","۹","۱۱"),2),
 Question("ورزش","کدام ورزش رزمی کره‌ای است؟", listOf("تکواندو","کاراته","جودو","ووشو"),0),
 Question("ورزش","در فوتبال، ضربهٔ کرنر از کدام محل زده می‌شود؟", listOf("نقطهٔ پنالتی","قوس وسط","گوشهٔ زمین","خط دروازه"),2),
 Question("ورزش","در مسابقات فرمول یک، وسیلهٔ اصلی رقابت چیست؟", listOf("موتورسیکلت","خودروی مسابقه‌ای","قایق","دوچرخه"),1),

 Question("هنر و ادبیات","سرایندهٔ شاهنامه کیست؟", listOf("سعدی","حافظ","فردوسی","مولوی"),2),
 Question("هنر و ادبیات","نقاشی مونالیزا اثر کدام هنرمند است؟", listOf("ون‌گوگ","لئوناردو داوینچی","پیکاسو","رامبرانت"),1),
 Question("هنر و ادبیات","کتاب گلستان اثر کیست؟", listOf("سعدی","عطار","خیام","نظامی"),0),
 Question("هنر و ادبیات","کدام ساز ایرانی دارای سیم و کاسهٔ طنینی است؟", listOf("نی","تار","دف","سنج"),1),
 Question("هنر و ادبیات","شاعر مثنوی معنوی کیست؟", listOf("مولوی","حافظ","باباطاهر","رودکی"),0),
 Question("هنر و ادبیات","کدام هنر با چیدن قطعات کوچک رنگی ساخته می‌شود؟", listOf("نگارگری","موزاییک","خوشنویسی","قلم‌زنی"),1),
 Question("هنر و ادبیات","نویسندهٔ رمان بینوایان کیست؟", listOf("ویکتور هوگو","چارلز دیکنز","تولستوی","داستایفسکی"),0),
 Question("هنر و ادبیات","کدام شاعر به لسان‌الغیب معروف است؟", listOf("سعدی","حافظ","فردوسی","سنایی"),1),
 Question("هنر و ادبیات","هنر نوشتن زیبا و هنرمندانه چه نام دارد؟", listOf("تذهیب","خوشنویسی","معرق","سفالگری"),1),
 Question("هنر و ادبیات","کدام ساز کوبه‌ای ایرانی است؟", listOf("سه‌تار","تار","دف","کمانچه"),2),
 Question("هنر و ادبیات","نویسندهٔ شازده کوچولو کیست؟", listOf("ژول ورن","آنتوان دو سنت‌اگزوپری","مارک تواین","آندره ژید"),1),
 Question("هنر و ادبیات","کدام شاعر رباعیات مشهور فارسی را سروده است؟", listOf("خیام","نظامی","جامی","عنصری"),0),
 Question("هنر و ادبیات","در تئاتر، متن گفت‌وگوها و کنش‌های نمایش چه نام دارد؟", listOf("فیلمنامه","نمایشنامه","رمان","سناریوی مستند"),1),
 Question("هنر و ادبیات","کدام سبک نقاشی با نقطه‌های رنگی کوچک شناخته می‌شود؟", listOf("امپرسیونیسم","نقطه‌چینی","کوبیسم","سوررئالیسم"),1),
 Question("هنر و ادبیات","آرامگاه حافظ در کدام شهر است؟", listOf("تهران","شیراز","تبریز","نیشابور"),1),
 Question("هنر و ادبیات","کدام شاعر منظومهٔ خسرو و شیرین را سروده است؟", listOf("نظامی گنجوی","فردوسی","عطار","سنایی"),0),
 Question("هنر و ادبیات","هنر ساخت تصویر با دوربین چیست؟", listOf("عکاسی","مجسمه‌سازی","نقاشی دیواری","چاپ دستی"),0),
 Question("هنر و ادبیات","کدام ساز با دمیدن هوا نواخته می‌شود؟", listOf("نی","تنبک","سنتور","تار"),0),
 Question("هنر و ادبیات","اثر مشهور هملت نوشتهٔ کیست؟", listOf("شکسپیر","گوته","مولیر","چخوف"),0),
 Question("هنر و ادبیات","کدام شاعر معاصر ایرانی سرایندهٔ شعر صدای پای آب است؟", listOf("نیما یوشیج","سهراب سپهری","اخوان ثالث","فروغ فرخزاد"),1)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MindChallengeApp() }
    }
}

@Composable
fun MindChallengeApp() {
    val bg = Color(0xFF0B1020)
    val card = Color(0xFF18233B)
    val accent = Color(0xFF7C5CFC)
    var selected by remember { mutableStateOf("همهٔ دسته‌ها") }
    var active by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var questions by remember { mutableStateOf(emptyList<Question>()) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableIntStateOf(-1) }
    var seconds by remember { mutableIntStateOf(20) }
    var best by remember { mutableIntStateOf(0) }

    fun start() {
        questions = (if (selected == "همهٔ دسته‌ها") bank else bank.filter { it.category == selected }).shuffled().take(10)
        index = 0; score = 0; chosen = -1; seconds = 20; active = true; finished = false
    }
    LaunchedEffect(active, index, chosen) {
        if (active && chosen == -1 && !finished) {
            while (seconds > 0 && chosen == -1) { delay(1000); seconds-- }
            if (seconds == 0 && chosen == -1) chosen = -2
        }
    }
    val q = questions.getOrNull(index)
    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bg, surface = card)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF171D3A), bg)))) {
            CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    if (!active && !finished) {
                        Text("چالش ذهن", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("دانشت رو به چالش بکش!", color = Color(0xFFB8C2DC), fontSize = 16.sp)
                        Spacer(Modifier.height(32.dp))
                        Text("یک دسته انتخاب کن", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(Modifier.height(12.dp))
                        listOf("همهٔ دسته‌ها","دانش عمومی","علوم","تاریخ و جغرافیا","ورزش","هنر و ادبیات").forEach { item ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(if(selected==item) accent.copy(alpha=.28f) else card, RoundedCornerShape(16.dp)).clickable { selected=item }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item, color = Color.White, fontWeight = if(selected==item) FontWeight.Bold else FontWeight.Medium)
                                Spacer(Modifier.weight(1f))
                                if(selected==item) Text("✓", color = Color(0xFFBDAEFF), fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = { start() }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) { Text("شروع بازی", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                    } else if (active && q != null) {
                        Text("چالش ذهن", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("سؤال ${index+1} از ${questions.size}", color = Color.LightGray)
                            Text("امتیاز: $score", color = Color(0xFFBDAEFF), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(progress = { (index+1f)/questions.size }, modifier = Modifier.fillMaxWidth(), color = accent)
                        Spacer(Modifier.height(18.dp))
                        Text("زمان باقی‌مانده: $seconds ثانیه", color = if(seconds<=5) Color(0xFFFF7777) else Color(0xFFFFD166), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(20.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(22.dp)) {
                                Text(q.category, color = Color(0xFFBDAEFF), fontSize = 13.sp)
                                Spacer(Modifier.height(12.dp))
                                Text(q.text, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        q.options.forEachIndexed { i, option ->
                            val isCorrect = i == q.answer
                            val color = when { chosen == -1 -> card; isCorrect -> Color(0xFF176B52); chosen == i -> Color(0xFF8A303C); else -> card }
                            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(color, RoundedCornerShape(14.dp)).clickable(enabled = chosen == -1) { chosen=i; if(i==q.answer) score+=10 }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(option, color = Color.White, fontSize = 16.sp)
                            }
                        }
                        if(chosen != -1) {
                            Spacer(Modifier.height(12.dp))
                            Text(if(chosen==q.answer) "آفرین! پاسخ درست بود." else "پاسخ درست: ${q.options[q.answer]}", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = { if(index+1 < questions.size) { index++; chosen=-1; seconds=20 } else { active=false; finished=true; if(score>best) best=score } }, modifier = Modifier.fillMaxWidth()) { Text(if(index+1<questions.size) "سؤال بعدی" else "دیدن نتیجه") }
                        }
                    } else {
                        Text("پایان بازی", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        Text("امتیاز تو: $score از ${questions.size*10}", color = Color(0xFFBDAEFF), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("بهترین امتیاز این اجرا: $best", color = Color.LightGray)
                        Spacer(Modifier.height(25.dp))
                        Button(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text("شروع دوباره") }
                        TextButton(onClick = { finished=false }) { Text("بازگشت به صفحهٔ اصلی", color = Color.White) }
                    }
                }
            }
        }
    }
}
