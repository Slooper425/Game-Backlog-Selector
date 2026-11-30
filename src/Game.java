
public class Game {
    // Enum storage to make organization easier
    public enum Category {
        BACKLOG,
        PLAYING,
        COMPLETED;

        @Override
        public String toString() {
            String name = name().toLowerCase();
            return Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
    }

    private String title;
    private Category category;

    public Game(String title, Category category) {
        this.title = title;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return title;
    }
}
