package lk.javainstitute.bookshelf.model;

public class CategoryData {

    private int iconResource;

    private int categoryResourceTd;

    private String name;

    public CategoryData(String name, int iconResource) {
        this.name = name;
        this.iconResource = iconResource;
    }
    public CategoryData(int categoryResourceTd, String name) {
        this.categoryResourceTd = categoryResourceTd;
        this.name = name;
    }

    public int getCategoryResourceTd() {
        return categoryResourceTd;
    }

    public void setCategoryResourceTd(int categoryResourceTd) {
        this.categoryResourceTd = categoryResourceTd;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIconResource() {
        return iconResource;
    }

}
