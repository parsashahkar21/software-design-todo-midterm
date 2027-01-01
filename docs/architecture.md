# معماری نهایی و مقایسه رفتار

## مسیر وابستگی

`Main → ConsoleUi → Actions ← TodoService → AuthService / ListService / TaskService`
سرویس‌ها فقط به واسط‌های `UserRepository`، `ListRepository` و `TaskRepository` وابسته‌اند. کلاس Ownership قواعد مشترک مالکیت را اعمال می‌کند. پیاده‌سازی‌های درون‌حافظه‌ای در لایهٔ repository/memory قرار دارند و فقط در Main ساخته می‌شوند. مدل و مقادیر immutable هستند؛ CLI شیء مخزن نمی‌گیرد. ساعت از سازنده تزریق می‌شود تا بررسی تاریخ تکرارپذیر باشد.

## پنج اصل SOLID

| اصل | تصمیم و شاهد در کد |
|---|---|
| SRP | AuthService مدیریت حساب/نشست؛ ListService مدیریت فهرست؛ TaskService چرخهٔ کار؛ Ownership مجوز؛ ConsoleUi تعامل؛ مخزن فقط ذخیره/بازیابی. |
| OCP | جایگزینی ذخیره‌سازی درون‌حافظه‌ای با پیاده‌سازی جدید از طریق واسط‌ها بدون تغییر سرویس یا CLI؛ Main سیم‌بندی را تغییر می‌دهد. |
| LSP | تمام پیاده‌سازی‌ها موظف‌اند قرارداد نتیجهٔ خالی و DataAccessException را حفظ کنند. RepositoryTest جانشینی مخزن خراب را می‌آزماید. |
| ISP | مخزن‌های حساب، فهرست و کار جدا هستند؛ هر سرویس فقط واسط‌های موردنیاز را می‌گیرد. Actions قرارداد کلیِ مصرف‌کنندهٔ CLI است. |
| DIP | سرویس‌ها به UserRepository، ListRepository و TaskRepository وابسته‌اند نه کلاس‌های InMemory؛ وابستگی‌ها با constructor injection می‌آیند؛ Main تنها composition root است. |

## قرارداد مخزن‌ها

پیش‌شرط همهٔ متدها: مقادیر دامنه معتبر، شناسه‌های تعلق توسط سرویس بررسی شده‌اند. اجرا تک‌ریسمانی است؛ عملیات نوشتن در مخزن درون‌حافظه‌ای اتمی‌اند. ترتیب نتایج مخزن تعریف نشده، سرویس ترتیب لازم را اعمال می‌کند. هر خطای دسترسی واقعی با DataAccessException نمایش داده می‌شود؛ Optional.empty یا فهرست خالی فقط نشان‌دهندهٔ موفقیت جست‌وجو بدون نتیجه است. هیچ متد جست‌وجویی null برنمی‌گرداند. نمونه‌های مدل immutable و مجموعه‌های نتایج snapshot هستند.

| واسط | متد | نتیجه / شرط |
|---|---|---|
| UserRepository | Optional<User> findByUsername(Username) | حساب منطبق یا Optional.empty؛ نام نرمال‌شده و حساس به حروف. |
| UserRepository | User insert(Username, PasswordDigest) | ذخیره با ID جدید؛ نام تکراری/خطا با DataAccessException؛ بدون ذخیرهٔ رمز خام. |
| ListRepository | Optional<TaskList> findById(long) | شناسهٔ منطبق یا Optional.empty. |
| ListRepository | List<TaskList> findByOwner(long) | تمام فهرست‌های مالک یا لیست خالی. |
| ListRepository | TaskList insert(long, ListName) | شناسهٔ جدید؛ نام تکراری در مالک یا شکست با DataAccessException. |
| ListRepository | void delete(long) | حذف شناسهٔ موجود؛ عدم وجود یا شکست با DataAccessException؛ خالی‌بودن توسط سرویس. |
| TaskRepository | Optional<Task> findById(long) | شناسهٔ منطبق یا Optional.empty. |
| TaskRepository | List<Task> findByList(long) | تمام کارهای فهرست یا لیست خالی. |
| TaskRepository | Task insert(long, Title, Priority, LocalDate, TaskStatus) | ذخیرهٔ مقادیر و ID جدید؛ شکست با DataAccessException. |
| TaskRepository | void replace(Task) | جایگزینی اتمی؛ شناسه باید موجود و listId بدون تغییر باشد. |
| TaskRepository | void delete(long) | حذف موجود؛ عدم وجود یا شکست با DataAccessException. |

## مسئولیت‌ها و مقایسهٔ تک‌تک داستان‌ها

نسخه اولیه: TodoService (نقشه‌های LinkedHashMap) و همان Actions و CLI؛ نسخه نهایی: سرویس‌های تفکیک‌شده. جدول زیر قرارداد رفتاری ثابت را نشان می‌دهد؛ آزمون خودکار مشترک و متن CLI برای هر دو اجرا می‌شود (جزئیات در behavior-results.txt).

| داستان | مسئولیت CLI | مسئولیت سرویس نهایی | متدهای مخزن در نهایی | رفتار اولیه و نهایی (ثابت) |
|---|---|---|---|---|
| 01 | ورودی نام/رمز، پیام | AuthService.register: اعتبار/یکتایی/هش | User.findByUsername, insert | حساب معتبر ساخته؛ تکراری/رمز کوتاه رد؛ مهمان می‌ماند |
| 02 | نام/رمز، اعلام نتیجه | AuthService.login: بررسی هش، نشست | User.findByUsername | ورود درست؛ غلط همچنان مهمان |
| 03 | فرمان خروج | AuthService.logout: پاک‌کردن Session | ندارد | خروج و اجبار ورود دوباره برای ۴..۱۲ |
| 04 | نام فهرست | ListService.createList: مالک/اعتبار/یکتایی | List.findByOwner, insert | نام ۱..۴۰، یکتا برای مالک؛ رد بدون تغییر |
| 05 | نمایش ID/نام/تعداد یا پیام خالی | ListService.lists: فقط فهرست‌های مالک، شمارش PENDING | List.findByOwner; Task.findByList | فهرست خالی صفر، بدون فهرست پیام |
| 06 | ID و پیام دلیل رد | ListService.deleteList + Ownership | List.findById, delete; Task.findByList | حذف فقط بدون هر نوع کار |
| 07 | ID/عنوان/اولویت/تاریخ و parse | TaskService.addTask: مالکیت/اعتبار/وضعیت ابتدایی | List.findById; Task.insert | ID یکتا؛ عنوان تکراری مجاز، PENDING، مهلت معتبر/اختیاری |
| 08 | ID، نمایش تمام ۵ فیلد | TaskService.tasks: مالکیت و ترتیب ID | List.findById; Task.findByList | بدون مهلت/پیام خالی، عدم افشای داده دیگران |
| 09 | ID، مقادیر جدید/علامت = یا خالی | TaskService.editTask: PENDING، همهٔ اعتبارسنجی پیش از replace | Task.findById, replace; List.findById | تغییر اتمی؛ حذف مهلت؛ DONE یا نامعتبر رد |
| 10 | ID، انتخاب وضعیت | TaskService.changeStatus: رد وضعیت یکسان | Task.findById, replace; List.findById | تغییر دوطرفه، تعداد باقی‌مانده به‌روز |
| 11 | ID، تأیید y/n | TaskService.checkTask/deleteTask: مالکیت و تأیید | Task.findById, delete; List.findById | دو وضعیت قابل حذف؛ انصراف بدون تغییر |
| 12 | نمایش کار و نام فهرست | TaskService.overdue: Clock، فیلتر/ترتیب | List.findByOwner; Task.findByList | فقط PENDING با تاریخ قبل امروز، مرتب مهلت و ID |

در نسخهٔ نهایی خطای فرضی مخزن نیز از نتیجهٔ خالی متمایز است؛ نسخهٔ اولیه مخزن مستقل نداشت. این رفتار جدید مربوط به شکست زیرساخت است، نه تغییر در ۱۲ داستان کاربری. رمز در حافظه به‌صورت هش PBKDF2-HMAC-SHA256، نمک تصادفی ۱۶ بایتی و تعداد تکرار ذخیره می‌شود؛ اطلاعات با خروج از برنامه از بین می‌روند. تاریخ جاری بر مبنای ساعت سیستم و منطقه زمانی پیش‌فرض JVM است.
