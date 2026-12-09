/**
 * 第 2 课：封装（Encapsulation）。
 *
 * 本课重点：
 * 1. 字段使用 private 隐藏实现细节。
 * 2. 构造器负责建立对象的合法初始状态。
 * 3. this 区分字段和参数，也可在构造器之间委托调用。
 * 4. 对外提供有意义的方法，而不是直接暴露所有字段。
 * 5. 封装的目标是保护“对象不变量”，不只是机械地生成 getter/setter。
 */
public class Lesson02_Encapsulation {

    public static void main(String[] args) {
        System.out.println("===== 1. 通过构造器创建合法对象 =====");

        BankAccount account = new BankAccount("A1001", "小明", 500.0);
        System.out.println(account);

        System.out.println("\n===== 2. 通过方法修改状态 =====");

        account.deposit(250.0);
        account.withdraw(100.0);
        System.out.println("当前余额: " + account.getBalance());

        // account.balance = 999999; // 编译错误：balance 是 private，外部不能直接修改
        // account.owner = "";       // 编译错误：owner 也是 private

        System.out.println("\n===== 3. 非法参数被拦截 =====");

        try {
            account.deposit(-50.0);
        } catch (IllegalArgumentException exception) {
            System.out.println("存款失败: " + exception.getMessage());
        }

        try {
            account.withdraw(10_000.0);
        } catch (IllegalArgumentException exception) {
            System.out.println("取款失败: " + exception.getMessage());
        }

        System.out.println("失败操作没有破坏余额: " + account.getBalance());

        System.out.println("\n===== 4. setter 也应进行校验 =====");

        account.setOwner("张明");
        System.out.println("修改后的户名: " + account.getOwner());

        try {
            account.setOwner(" ");
        } catch (IllegalArgumentException exception) {
            System.out.println("户名修改失败: " + exception.getMessage());
        }

        System.out.println("\n===== 5. static 成员属于类 =====");

        BankAccount second = new BankAccount("A1002", "小红", 1000.0);
        System.out.println(account.getAccountId() + " 看到的利率: "
                + BankAccount.getAnnualInterestRate());
        System.out.println(second.getAccountId() + " 看到的利率: "
                + BankAccount.getAnnualInterestRate());
        System.out.println("账户总数: " + BankAccount.getAccountCount());
    }
}

/**
 * 银行账户：对外只暴露必要行为，内部保证余额和户名始终合法。
 *
 * 这里没有 public 修饰，所以它只能被本文件中的代码直接使用。
 * 实际项目中通常会将不同类拆到各自文件中，并按功能放入不同包。
 */
class BankAccount {
    // 所有实例共享的静态字段：属于 BankAccount 类，不属于某个具体账户。
    private static int accountCount = 0;
    private static final double ANNUAL_INTEREST_RATE = 0.02;

    // 账户编号创建后不应再改变，因此用 final 表达这个约束。
    private final String accountId;

    // 这些字段私有化后，只能通过本类方法读取或修改。
    private String owner;
    private double balance;

    public BankAccount(String accountId, String owner, double initialBalance) {
        // 构造器也要校验参数，不能假设调用者传入的数据永远正确。
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("账户编号不能为空");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("初始余额不能为负数");
        }

        this.accountId = accountId; // this.accountId 是字段，accountId 是参数
        this.owner = requireValidOwner(owner);
        this.balance = initialBalance;
        accountCount++;             // 每成功创建一个账户，类计数器加一
    }

    public String getAccountId() {
        return accountId; // 只提供读取方法，不提供修改账户编号的 setter
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        // setter 不是简单赋值，它维护 owner 不能为空这一不变量。
        this.owner = requireValidOwner(owner);
    }

    public double getBalance() {
        return balance; // 余额可读，但不能通过 setter 随意改写
    }

    public void deposit(double amount) {
        requirePositiveAmount(amount);
        balance += amount;
    }

    public void withdraw(double amount) {
        requirePositiveAmount(amount);
        if (amount > balance) {
            throw new IllegalArgumentException("余额不足");
        }
        balance -= amount;
    }

    public static double getAnnualInterestRate() {
        return ANNUAL_INTEREST_RATE;
    }

    public static int getAccountCount() {
        return accountCount;
    }

    private static String requireValidOwner(String owner) {
        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("户名不能为空");
        }
        return owner.trim(); // 返回清理过的值，保证字段格式统一
    }

    private static void requirePositiveAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("金额必须大于 0");
        }
    }

    @Override
    public String toString() {
        // toString 让对象在被打印时显示可读信息，而不是默认的类名和哈希码。
        return "BankAccount{" +
                "accountId='" + accountId + '\'' +
                ", owner='" + owner + '\'' +
                ", balance=" + balance +
                '}';
    }
}
