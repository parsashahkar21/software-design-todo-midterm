# To Do List | مدیریت کارهای روزانه

میان‌ترم عملی فردی درس اصول طراحی نرم‌افزار  
**پارسا شاهکار — 40213422**  
دانشکدهٔ ریاضی و علوم کامپیوتر | استاد: دکتر هانیه فلاح

برنامهٔ Java با رابط خط فرمان فارسی، ذخیره‌سازی درون‌حافظه‌ای و معماری لایه‌ای. تمام ۱۲ داستان کاربری و شرایط پذیرش تکلیف پیاده‌سازی شده‌اند. داده‌ها فقط در زمان اجرای برنامه باقی می‌مانند.

## اجرا

به JDK 17 یا بالاتر نیاز دارد؛ هیچ وابستگی خارجی یا ابزار build جدا لازم نیست.

```bash
java -version
javac -version
./scripts/run.sh
```

اگر `JAVA_HOME` تعیین شده باشد، اسکریپت‌ها همان JDK را به کار می‌برند. برای ساخت دستی در Bash/zsh:

```bash
mkdir -p build/classes
find src/main/java -name '*.java' > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt
java -cp build/classes ir.todo.Main
```

در ویندوز با PowerShell:

```powershell
New-Item -ItemType Directory -Force build/classes
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -encoding UTF-8 -d build/classes $sources
java -cp build/classes ir.todo.Main
```

### فرمان‌ها

| شماره | عملیات | شماره | عملیات |
|---|---|---|---|
| 1 | ثبت‌نام | 7 | افزودن کار |
| 2 | ورود | 8 | مشاهدهٔ کارهای فهرست |
| 3 | خروج از حساب | 9 | ویرایش کار |
| 4 | ساخت فهرست | 10 | تغییر وضعیت |
| 5 | مشاهدهٔ فهرست‌ها | 11 | حذف کار با تأیید |
| 6 | حذف فهرست خالی | 12 | مشاهدهٔ کارهای عقب‌افتاده |
| 0 | پایان برنامه | | |

ثبت‌نام حساب را ایجاد می‌کند، سپس با گزینه ۲ وارد شوید. شناسه‌ها در زمان ساخت نمایش داده می‌شوند. اولویت ۱ کم، ۲ متوسط، ۳ زیاد است. مهلت را به صورت تاریخ میلادی `YYYY-MM-DD` یا خالی وارد کنید. در ویرایش `=` یعنی نگه‌داشتن مقدار، مهلت خالی یعنی حذف مهلت. وضعیت ۱ انجام‌نشده و ۲ انجام‌شده؛ برای حذف کار پاسخ `y` (تأیید) یا `n` (انصراف) بدهید. در نسخهٔ خط فرمان، هنگام ورود رمز از ورودی استاندارد خوانده می‌شود و echo ترمینال به طور پیش‌فرض قابل مشاهده است؛ رمز خام در مخزن ذخیره نمی‌شود.

### نمونهٔ اجرا

ساخت حساب، ورود، ساخت فهرست و کار بدون مهلت، مشاهده و تغییر وضعیت:

```bash
printf '1\nstudent\npassword123\n2\nstudent\npassword123\n4\nStudy\n7\n1\nRead chapter\n3\n\n8\n1\n10\n1\n2\n5\n0\n' | ./scripts/run.sh
```

## ساختار پروژه

```text
src/main/java/ir/todo/
  Main.java                  composition root
  cli/                       رابط خط فرمان
  model/                     موجودیت، اشیای مقداری، قوانین دامنه، نشست
  service/                   Actions، facade و سرویس‌های متمرکز
  repository/                واسط‌های مخزن
    memory/                  پیاده‌سازی‌های درون‌حافظه‌ای
  error/                     خطای مستقل دسترسی به داده
src/test/java/ir/todo/       آزمون پذیرش/CLI و قرارداد مخزن‌ها
docs/
  domain/                    مدل دامنه، ۱۲ داستان، Mermaid و TikZ/PDF
  architecture.md            SOLID، قراردادها و جدول مقایسهٔ رفتار
  behavior-results.txt       خروجی واقعی آزمون‌ها
  uml/                       نمودارهای UML با منابع TikZ و PDF
  git-workflow.md            شاخه‌ها و PRها
  report/                    گزارش PDF و منبع LaTeX
scripts/                     ساخت، اجرا، تست، مقایسه، رندر و انتشار
.github/workflows/ci.yml     بررسی Java 17 در GitHub Actions
```

## آزمون‌ها

```bash
./scripts/test.sh
./scripts/compare.sh
```

آزمون پذیرش مشترک: ۱۲ داستان، ۱۰۵ assertion و transcript قطعی CLI. آزمون نهایی: ۲۳ assertion اضافی برای قرارداد مخزن‌ها و جانشینی. مقایسهٔ نسخه‌ها خروجی تست‌ها و transcript را با نسخهٔ اولیهٔ ثبت‌شده در `phase/02-initial` diff می‌کند. در clone تازه اگر شاخهٔ محلی وجود نداشت: `git branch phase/02-initial origin/phase/02-initial`.

## مستندات

- [طراحی دامنه](docs/domain/domain.md) و منابع داستان‌ها در همان پوشه.
- [معماری، SOLID، قراردادها و مقایسهٔ ۱۲ داستان](docs/architecture.md)
- [نتایج واقعی](docs/behavior-results.txt)
- [UML و فایل‌های قابل ویرایش](docs/uml/README.md)
- [گزارش نهایی PDF](docs/report/report.pdf)
- [گردش شاخه‌ها](docs/git-workflow.md)

ساخت مجدد نمودارها و گزارش نیازمند TeX Live شامل TikZ، XeLaTeX، XePersian و فونت Amiri (همراه TeX Live) است؛ PDFهای ساخته‌شده از قبل در مخزن هستند.

## تصمیم‌های طراحی

نام‌ها با `strip()` نرمال و مقایسهٔ یکتایی حساس به حروف است. طول رشته بر حسب code point است. IDها مثبت و افزایشی و در هر نوع موجودیت یکتا هستند. کارها فقط در چارچوب فهرست مالک دیده یا تغییر می‌کنند. تاریخ جدید باید امروز یا بعد از آن باشد؛ مهلت موجود با گذشت زمان می‌تواند عقب افتاده شود. شمارش باقی‌مانده محاسبه می‌شود و دادهٔ تکراری ذخیره نمی‌شود. تمام تغییرها پس از اعتبارسنجی کامل انجام می‌شوند؛ اجرای برنامه تک‌ریسمانی است. رمز با PBKDF2 و نمک تصادفی، نه به صورت متن خام، ذخیره می‌شود.
