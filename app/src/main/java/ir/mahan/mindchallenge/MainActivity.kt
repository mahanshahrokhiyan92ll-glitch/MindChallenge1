package ir.mahan.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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


private data class GameTheme(val name:String,val primary:Color,val background:Color,val panel:Color,val accent:Color,val cost:Int)
private val gameThemes = listOf(
 GameTheme("شب بنفش",Color(0xFF8968FF),Color(0xFF090E1E),Color(0xFF17223D),Color(0xFF4AD9D0),0),
 GameTheme("اقیانوس",Color(0xFF1597C8),Color(0xFF071923),Color(0xFF123044),Color(0xFF63E6D8),10),
 GameTheme("زمرد",Color(0xFF20A477),Color(0xFF071B18),Color(0xFF14352C),Color(0xFFB4F28B),10),
 GameTheme("غروب",Color(0xFFE07848),Color(0xFF21100D),Color(0xFF3B211C),Color(0xFFFFC078),10),
 GameTheme("یخی",Color(0xFF638DEB),Color(0xFF0B1428),Color(0xFF1A2A49),Color(0xFF9DEBFF),10)
)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MindChallengeApp() } }
}
private val stageTopics = listOf(
 listOf("دانش عمومی","علوم"), listOf("ورزش","تاریخ و جغرافیا"),
 listOf("هنر و ادبیات","دانش عمومی"), listOf("علوم","ورزش"),
 listOf("تاریخ و جغرافیا","هنر و ادبیات")
)
@Composable
fun MindChallengeApp() {
 val ctx=androidx.compose.ui.platform.LocalContext.current
 val prefs=remember { ctx.getSharedPreferences("mind_challenge",android.content.Context.MODE_PRIVATE) }
 var unlocked by remember { mutableIntStateOf(prefs.getInt("unlocked",1)) }
 var best by remember { mutableIntStateOf(prefs.getInt("best",0)) }
 var stars by remember { mutableIntStateOf(prefs.getInt("stars",0)) }
 var coins by remember { mutableIntStateOf(prefs.getInt("coins",120)) }
 var gems by remember { mutableIntStateOf(prefs.getInt("gems",10)) }
 var ownedThemes by remember { mutableStateOf(prefs.getString("ownedThemes","0") ?: "0") }
 var themeIndex by remember { mutableIntStateOf(prefs.getInt("themeIndex",0).coerceIn(0,4)) }
 var dailyStamp by remember { mutableStateOf(prefs.getString("dailyStamp","") ?: "") }
 var dailyMode by remember { mutableStateOf(false) }
 var eliminated by remember { mutableStateOf(setOf<Int>()) }
 var page by remember { mutableStateOf("home") }
 var stage by remember { mutableIntStateOf(1) }
 var picker by remember { mutableStateOf(false) }
 var topic by remember { mutableStateOf("") }
 var active by remember { mutableStateOf(false) }
 var qs by remember { mutableStateOf(emptyList<Question>()) }
 var ix by remember { mutableIntStateOf(0) }
 var points by remember { mutableIntStateOf(0) }
 var answer by remember { mutableIntStateOf(-1) }
 var hintUsed by remember { mutableStateOf(false) }
 var seconds by remember { mutableIntStateOf(20) }
 val palette=gameThemes[themeIndex]
 val bg=palette.background; val panel=palette.panel; val violet=palette.primary; val aqua=palette.accent; val gold=Color(0xFFFFC857)
 fun todayStamp()=java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).format(java.util.Date())
 fun save(){prefs.edit().putInt("unlocked",unlocked).putInt("best",best).putInt("stars",stars).putInt("coins",coins).putInt("gems",gems).putString("ownedThemes",ownedThemes).putInt("themeIndex",themeIndex).putString("dailyStamp",dailyStamp).apply()}
 fun start(t:String){topic=t;qs=bank.filter{it.category==t}.shuffled().take(5);ix=0;points=0;answer=-1;eliminated=emptySet();hintUsed=false;seconds=20;active=true;page="play";picker=false}
 LaunchedEffect(active,ix,answer){if(active&&answer==-1){while(seconds>0&&answer==-1){delay(1000);seconds--};if(seconds==0&&answer==-1)answer=-2}}
 BackHandler(enabled=active) { /* جلوگیری از خروج ناخواسته در میانهٔ مرحله */ }
 MaterialTheme(colorScheme=darkColorScheme(primary=violet,secondary=aqua,background=bg,surface=panel)){
  CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl){
   Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF25244C),bg)))){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)){
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
      Row(verticalAlignment=Alignment.CenterVertically) {
       Surface(color=violet,shape=RoundedCornerShape(15.dp),modifier=Modifier.size(42.dp)) { Box(contentAlignment=Alignment.Center) { Text("؟",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Black) } }
       Spacer(Modifier.width(10.dp))
       Column { Text("چالش ذهن",fontSize=28.sp,fontWeight=FontWeight.Black,color=Color.White);Text("مسیر دانایی تو",fontSize=12.sp,color=Color(0xFFAAB5D2)) }
      }
      Text("★ $stars",color=gold,fontWeight=FontWeight.Bold,fontSize=18.sp)
     }
     Spacer(Modifier.height(16.dp))
     when(page){
      "play"->{
       val q=qs.getOrNull(ix)
       if(q!=null){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("مرحله $stage • "+(ix+1)+" از "+qs.size,color=Color.LightGray);Text("$seconds ثانیه",color=if(seconds<6) Color.Red else gold,fontWeight=FontWeight.Bold)}
        Spacer(Modifier.height(8.dp));LinearProgressIndicator(progress={ (ix+1f)/qs.size },modifier=Modifier.fillMaxWidth().height(7.dp),color=aqua)
        Spacer(Modifier.height(20.dp))
        Surface(color=panel,shape=RoundedCornerShape(24.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(22.dp)){Text(topic,color=aqua,fontSize=13.sp);Spacer(Modifier.height(15.dp));Text(q.text,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())}}
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
         for (r in 0..1) {
          Row(horizontalArrangement=Arrangement.spacedBy(10.dp), modifier=Modifier.fillMaxWidth()) {
           for (cIndex in 0..1) {
            val i=r*2+cIndex
            val opt=q.options[i]
            val c=when{answer==-1->Color(0xFF202D4D);i==q.answer->Color(0xFF176B52);answer==i->Color(0xFF8A303C);else->panel}
            Surface(color=if(i in eliminated)Color(0xFF101626) else c,shape=RoundedCornerShape(19.dp),modifier=Modifier.weight(1f).heightIn(min=112.dp).clickable(enabled=answer==-1&&i !in eliminated){answer=i;if(i==q.answer)points+=20}) {
             Column(Modifier.fillMaxSize().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
              Text(listOf("الف","ب","ج","د")[i],color=aqua,fontSize=13.sp,fontWeight=FontWeight.Bold)
              Spacer(Modifier.height(7.dp))
              Text(if(i in eliminated)"حذف شد" else opt,color=if(i in eliminated)Color.Gray else Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
             }
            }
           }
          }
         }
        }
        if(answer==-1){
         Spacer(Modifier.height(10.dp))
         OutlinedButton(onClick={if(!hintUsed&&coins>=70){coins-=70;hintUsed=true;eliminated=q.options.indices.filter{it!=q.answer}.shuffled().take(2).toSet();save()}},enabled=!hintUsed&&coins>=70,modifier=Modifier.fillMaxWidth()){Text(if(hintUsed)"راهنما استفاده شد" else "حذف دو گزینه • ۷۰ سکه  |  موجودی: $coins")}
        }
        if(answer!=-1){Text(if(answer==q.answer)"درست بود! +۲۰" else "پاسخ: "+q.options[q.answer],color=aqua,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));Button(onClick={
         if(ix+1<qs.size){ix++;answer=-1;eliminated=emptySet();hintUsed=false;seconds=20}else{
          active=false;page="result";val earned=when{points>=80->3;points>=40->2;points>0->1;else->0};stars+=earned;coins+=earned*20;if(points>best)best=points;if(earned>=2&&stage>=unlocked)unlocked=stage+1;if(dailyMode){coins+=20;gems+=1;dailyStamp=todayStamp();dailyMode=false};save()
         }
        },modifier=Modifier.fillMaxWidth()){Text(if(ix+1<qs.size)"سؤال بعدی" else "نتیجه مرحله")}}
       }
      }
      "result"->{
       val earned=when{points>=80->3;points>=40->2;points>0->1;else->0}
       Surface(color=panel,shape=RoundedCornerShape(26.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("پایان مرحله",fontSize=26.sp,color=Color.White,fontWeight=FontWeight.Black);Text("★".repeat(earned)+"☆".repeat(3-earned),fontSize=36.sp,color=gold);Text("$points امتیاز",fontSize=28.sp,color=aqua,fontWeight=FontWeight.Bold);Text(if(earned>=2)"مرحله بعد باز شد!" else "دو ستاره بگیر تا مرحله بعد باز شود",color=Color.LightGray);Spacer(Modifier.height(20.dp));Button(onClick={page="home"}){Text("بازگشت به مراحل")};TextButton(onClick={picker=true}){Text("تکرار مرحله",color=Color.White)}}}
      }
      "records"->{Text("رکوردهای من",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Bold);InfoCard("بالاترین امتیاز","$best",gold);InfoCard("ستاره‌ها","$stars",aqua);InfoCard("مرحله بازشده","$unlocked",violet)}
      "daily"->{
       Text("چالش روزانه",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Bold)
       InfoCard("پاداش تکمیل","۲۰ سکه + ۱ الماس",gold)
       InfoCard("وضعیت امروز",if(dailyStamp==java.time.LocalDate.now().toString())"تکمیل شده" else "آماده شروع",aqua)
       Text("هر روز یک بار پنج سؤال تازه پاسخ بده و پاداش بگیر.",color=Color(0xFFB8C2DC),fontSize=13.sp)
       Button(onClick={if(dailyStamp!=java.time.LocalDate.now().toString()){dailyMode=true;stage=unlocked;picker=true}},enabled=dailyStamp!=java.time.LocalDate.now().toString(),modifier=Modifier.fillMaxWidth()){Text(if(dailyStamp==java.time.LocalDate.now().toString())"پاداش امروز دریافت شده" else "شروع چالش روزانه")}
      }
      "awards"->{
       Text("دستاوردها",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Bold)
       InfoCard("اولین قدم",if(unlocked>=1)"✓ دریافت شد" else "قفل",aqua)
       InfoCard("ستاره‌چین • ۳ ستاره",if(stars>=3)"✓ دریافت شد" else "$stars از ۳",gold)
       InfoCard("قهرمان مراحل • مرحله ۵",if(unlocked>=5)"✓ دریافت شد" else "مرحله $unlocked از ۵",violet)
       InfoCard("ذخیره‌کننده • ۵۰۰ سکه",if(coins>=500)"✓ دریافت شد" else "$coins از ۵۰۰",gold)
       InfoCard("کلکسیونر • ۳ تم",if(ownedThemes.split(",").size>=3)"✓ دریافت شد" else "${ownedThemes.split(",").size} از ۳",aqua)
      }
      "store"->{
       Text("فروشگاه",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Bold)
       Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){Text("🪙 $coins سکه",color=gold,fontWeight=FontWeight.Bold);Text("💎 $gems الماس",color=aqua,fontWeight=FontWeight.Bold)}
       Spacer(Modifier.height(10.dp))
       InfoCard("راهنما","۷۰ سکه • حذف دو گزینه",gold)
       Text("تم‌های بازی",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
       gameThemes.forEachIndexed{idx,th->
        val owned=ownedThemes.split(",").contains(idx.toString())
        Surface(color=th.panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{
         if(owned){themeIndex=idx;save()}else if(gems>=th.cost){gems-=th.cost;ownedThemes=ownedThemes+","+idx;themeIndex=idx;save()}
        }){
         Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
          Surface(color=th.primary,shape=RoundedCornerShape(10.dp),modifier=Modifier.size(34.dp)){}
          Spacer(Modifier.width(10.dp));Text(th.name,color=Color.White,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
          Text(if(owned){if(themeIndex==idx)"فعال" else "انتخاب"}else "💎 ${th.cost}",color=th.accent,fontWeight=FontWeight.Bold)
         }
        }
       }
      }
      else->{
       Surface(color=Color(0xFF292653),shape=RoundedCornerShape(23.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp)){Text("آماده‌ای رکورد بزنی؟",fontSize=20.sp,color=Color.White,fontWeight=FontWeight.Bold);Text("هر مرحله، دو موضوع برای انتخاب و پنج سؤال تازه.",color=Color(0xFFC6C8E5),fontSize=13.sp);Spacer(Modifier.height(12.dp));Text("مرحله باز: $unlocked     رکورد: $best",color=aqua,fontWeight=FontWeight.Bold)}}
       Spacer(Modifier.height(16.dp));Text("مسیر مراحل",fontSize=21.sp,color=Color.White,fontWeight=FontWeight.ExtraBold);Text("با گرفتن حداقل دو ستاره، مرحله بعد را آزاد کن.",fontSize=12.sp,color=Color(0xFFAAB5D2));Spacer(Modifier.height(10.dp))
       Column(Modifier.fillMaxWidth()){
        (1..15).forEach{n->val open=n<=unlocked;val current=n==unlocked
         Surface(color=if(current)Color(0xFF343064) else panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth().padding(vertical=4.dp).clickable(enabled=open){stage=n;picker=true}){
          Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){
           Surface(color=if(open)violet else Color(0xFF30384E),shape=RoundedCornerShape(12.dp)){Box(Modifier.size(38.dp),contentAlignment=Alignment.Center){Text(if(open)"$n" else "🔒",color=Color.White,fontWeight=FontWeight.Bold)}}
           Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text("مرحله $n",color=Color.White,fontWeight=FontWeight.Bold);Text(if(open)"دو موضوع برای انتخاب" else "با تکمیل مرحله قبلی باز می‌شود",color=Color(0xFFAAB5D2),fontSize=11.sp)}
           Text(if(open)"ورود ←" else "قفل",color=if(open)aqua else Color.Gray,fontSize=12.sp)
          }
         }
        }
       }
      }
     }
     if(page!="play"&&page!="result"){
      Spacer(Modifier.height(8.dp));Row(Modifier.fillMaxWidth().background(Color(0xFF111A30),RoundedCornerShape(18.dp)).padding(4.dp),horizontalArrangement=Arrangement.SpaceEvenly){
       NavButton("خانه",page=="home"){page="home"};NavButton("روزانه",page=="daily"){page="daily"};NavButton("رکورد",page=="records"){page="records"};NavButton("جایزه",page=="awards"){page="awards"};NavButton("فروشگاه",page=="store"){page="store"}
      }
     }
    }
    if(picker){
     val pair=stageTopics[(stage-1)%stageTopics.size]
     androidx.compose.ui.window.Dialog(onDismissRequest={picker=false;dailyMode=false}){
      Surface(color=Color(0xFF1A2440),shape=RoundedCornerShape(25.dp)){Column(Modifier.padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
       Text("مرحله $stage",fontSize=24.sp,color=Color.White,fontWeight=FontWeight.Black);Text("یکی از دو موضوع را انتخاب کن",color=Color(0xFFB8C2DC),fontSize=13.sp);Spacer(Modifier.height(15.dp))
       pair.forEachIndexed{i,t->Surface(color=(if(i==0)violet else Color(0xFF168D91)).copy(alpha=.25f),shape=RoundedCornerShape(17.dp),modifier=Modifier.fillMaxWidth().padding(vertical=6.dp).clickable{start(t)}){Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically){Text(if(i==0)"✦" else "◈",color=aqua,fontSize=22.sp);Spacer(Modifier.width(12.dp));Text(t,color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Spacer(Modifier.weight(1f));Text("انتخاب ←",color=Color.White,fontSize=12.sp)}}}
       TextButton(onClick={picker=false;dailyMode=false}){Text("لغو",color=Color.LightGray)}
      }}
     }
    }
   }
  }
 }
}
@Composable private fun InfoCard(label:String,value:String,tint:Color){Surface(color=Color(0xFF17223D),shape=RoundedCornerShape(17.dp),modifier=Modifier.fillMaxWidth().padding(vertical=5.dp)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text(label,color=Color.White,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f));Text(value,color=tint,fontSize=22.sp,fontWeight=FontWeight.Black)}}}
@Composable private fun NavButton(label:String,selected:Boolean,onClick:()->Unit){TextButton(onClick=onClick){Text(label,color=if(selected)Color(0xFF9D8BFF) else Color(0xFF9AA7C2),fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium,fontSize=12.sp)}}
