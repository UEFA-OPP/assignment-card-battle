package players;

// Тоглогчийн мана хүрэлцэхгүй үед шидэх Exception
public class InsufficientManaException extends RuntimeException {
    public InsufficientManaException(String message) {
        super(message);
    }
}