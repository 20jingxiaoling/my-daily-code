import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 第 10 课：图书借阅小项目。
 *
 * 这个项目把前面知识组合起来：
 * 1. 模型类：LibraryBook、LibraryMember 封装自身数据。
 * 2. 枚举：BookStatus 表示有限状态。
 * 3. 集合：Map 按编号查找，Set 记录借阅关系。
 * 4. 自定义受检异常：BorrowException 表示业务失败。
 * 5. 服务类：LibraryService 统一维护跨对象业务规则。
 * 6. 组合与委托：Service has-a 多个模型对象，并协调它们工作。
 *
 * 设计原则：
 * - 模型类负责“自己的状态是否合法”。
 * - 服务类负责“整个借阅流程是否合法”。
 * - main 只负责组织演示场景和展示结果。
 */
public class Lesson10_LibraryMiniProject {

    public static void main(String[] args) {
        LibraryService library = createLibrary();

        System.out.println("===== 1. 成功借书 =====");
        borrowAndPrint(library, "M001", "B001");

        System.out.println("\n===== 2. 业务异常场景 =====");
        borrowAndPrint(library, "M001", "B001"); // 同一读者不能重复借同一本书
        borrowAndPrint(library, "M002", "B001"); // 书已经被别人借走
        borrowAndPrint(library, "M999", "B002"); // 读者不存在

        System.out.println("\n===== 3. 归还后再借 =====");
        returnAndPrint(library, "M001", "B001");
        borrowAndPrint(library, "M002", "B001");

        System.out.println("\n===== 4. 添加重复编号会被拒绝 =====");
        try {
            library.addBook("B001", "重复编号的图书");
        } catch (IllegalArgumentException exception) {
            System.out.println("添加失败: " + exception.getMessage());
        }

        System.out.println("\n===== 5. 最终借阅报告 =====");
        library.printReport();
    }

    private static LibraryService createLibrary() {
        LibraryService library = new LibraryService("社区图书馆");
        library.addBook("B001", "Java 面向对象入门");
        library.addBook("B002", "数据结构基础");
        library.addMember("M001", "小明");
        library.addMember("M002", "小红");
        return library;
    }

    private static void borrowAndPrint(LibraryService library,
                                       String memberId,
                                       String bookId) {
        try {
            // borrowBook 声明了受检异常，因此调用处必须处理或继续抛出。
            library.borrowBook(memberId, bookId);
            System.out.println("借阅成功: " + memberId + " <- " + bookId);
        } catch (BorrowException exception) {
            System.out.println("借阅失败: " + exception.getMessage());
        }
    }

    private static void returnAndPrint(LibraryService library,
                                       String memberId,
                                       String bookId) {
        try {
            library.returnBook(memberId, bookId);
            System.out.println("归还成功: " + memberId + " -> " + bookId);
        } catch (BorrowException exception) {
            System.out.println("归还失败: " + exception.getMessage());
        }
    }
}

enum BookStatus {
    AVAILABLE("可借"),
    BORROWED("已借出");

    private final String label;

    BookStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

/**
 * 图书模型只管理自身编号、书名和状态。
 * 状态修改方法不公开给外部，因为它们只能由服务层在完整流程中调用。
 */
class LibraryBook {
    private final String id;
    private final String title;
    private BookStatus status;

    public LibraryBook(String id, String title) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("图书编号不能为空");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.status = BookStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BookStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == BookStatus.AVAILABLE;
    }

    // 包级访问：同一目录（实际项目通常是同一包）中的服务类可以调用。
    void markBorrowed() {
        if (!isAvailable()) {
            throw new IllegalStateException("图书已经借出");
        }
        status = BookStatus.BORROWED;
    }

    void markReturned() {
        if (isAvailable()) {
            throw new IllegalStateException("图书本来就在馆");
        }
        status = BookStatus.AVAILABLE;
    }
}

class LibraryMember {
    private static final int MAX_BORROWED_BOOKS = 2;

    private final String id;
    private final String name;
    private final Set<String> borrowedBookIds;

    public LibraryMember(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("读者编号不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("读者姓名不能为空");
        }
        this.id = id.trim();
        this.name = name.trim();

        // LinkedHashSet 既避免重复，又大致保留借书顺序。
        this.borrowedBookIds = new LinkedHashSet<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getBorrowedBookIds() {
        // 返回只读视图，外部不能直接往内部集合塞数据。
        return Collections.unmodifiableSet(borrowedBookIds);
    }

    public boolean hasBorrowed(String bookId) {
        return borrowedBookIds.contains(bookId);
    }

    public boolean canBorrowMore() {
        return borrowedBookIds.size() < MAX_BORROWED_BOOKS;
    }

    void recordBorrow(String bookId) {
        if (!canBorrowMore()) {
            throw new IllegalStateException("已达到最多借阅数量");
        }
        borrowedBookIds.add(bookId);
    }

    void recordReturn(String bookId) {
        if (!borrowedBookIds.remove(bookId)) {
            throw new IllegalStateException("该读者没有借这本书");
        }
    }
}

/**
 * 自定义受检异常专门表示借阅业务失败。
 * 如果直接用 RuntimeException，调用者很容易忘记处理可预期的业务情况。
 */
class BorrowException extends Exception {
    public BorrowException(String message) {
        super(message);
    }
}

/**
 * 服务类负责跨多个对象的规则：
 * - 查找读者和图书
 * - 检查书是否可借
 * - 检查读者借阅上限
 * - 同时更新图书状态和读者借阅记录
 */
class LibraryService {
    private final String libraryName;

    // TreeMap 按编号排序，保证打印顺序稳定，便于观察示例输出。
    private final Map<String, LibraryBook> books = new TreeMap<>();

    // LinkedHashMap 保留读者添加顺序。
    private final Map<String, LibraryMember> members = new LinkedHashMap<>();

    public LibraryService(String libraryName) {
        this.libraryName = libraryName;
    }

    public void addBook(String id, String title) {
        LibraryBook book = new LibraryBook(id, title);
        if (books.putIfAbsent(book.getId(), book) != null) {
            throw new IllegalArgumentException("图书编号已存在: " + id);
        }
    }

    public void addMember(String id, String name) {
        LibraryMember member = new LibraryMember(id, name);
        if (members.putIfAbsent(member.getId(), member) != null) {
            throw new IllegalArgumentException("读者编号已存在: " + id);
        }
    }

    public void borrowBook(String memberId, String bookId) throws BorrowException {
        LibraryMember member = findMember(memberId);
        LibraryBook book = findBook(bookId);

        if (member.hasBorrowed(bookId)) {
            throw new BorrowException(member.getName() + "已经借了《" + book.getTitle() + "》");
        }
        if (!member.canBorrowMore()) {
            throw new BorrowException(member.getName() + "已达到借阅上限");
        }
        if (!book.isAvailable()) {
            throw new BorrowException("《" + book.getTitle() + "》已被借出");
        }

        /*
         * 两个模型修改都发生在所有检查通过之后。
         * 对简单内存项目这样已足够；涉及数据库时通常还需要事务保证原子性。
         */
        book.markBorrowed();
        member.recordBorrow(bookId);
    }

    public void returnBook(String memberId, String bookId) throws BorrowException {
        LibraryMember member = findMember(memberId);
        LibraryBook book = findBook(bookId);

        if (!member.hasBorrowed(bookId)) {
            throw new BorrowException(member.getName() + "没有借《" + book.getTitle() + "》");
        }

        member.recordReturn(bookId);
        book.markReturned();
    }

    public void printReport() {
        System.out.println("图书馆: " + libraryName);
        System.out.println("藏书:");

        for (LibraryBook book : books.values()) {
            System.out.printf("  %s《%s》- %s%n",
                    book.getId(), book.getTitle(), book.getStatus().getLabel());
        }

        System.out.println("读者:");
        for (LibraryMember member : members.values()) {
            System.out.println("  " + member.getId() + " " + member.getName()
                    + "，已借: " + member.getBorrowedBookIds());
        }
    }

    private LibraryMember findMember(String memberId) throws BorrowException {
        LibraryMember member = members.get(memberId);
        if (member == null) {
            throw new BorrowException("读者不存在: " + memberId);
        }
        return member;
    }

    private LibraryBook findBook(String bookId) throws BorrowException {
        LibraryBook book = books.get(bookId);
        if (book == null) {
            throw new BorrowException("图书不存在: " + bookId);
        }
        return book;
    }
}
