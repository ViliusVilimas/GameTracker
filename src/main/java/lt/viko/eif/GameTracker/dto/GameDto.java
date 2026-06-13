package lt.viko.eif.GameTracker.dto;

import java.util.List;

/**
 * DTO for Game information sent to front-end
 * Contains: all game information with global user achievements and their categories
 */
public class GameDto {
    private Integer id;
    private String title;
    private String developer;
    private String publisher;
    private String releaseDate;
    private String genre;
    private String description;
    private String imgIconUrl;
    private String imgLogoUrl;
    private Integer price;
    private Integer initialPrice;
    private Integer discount;
    private String owners;
    private Integer positiveReviews;
    private Integer negativeReviews;
    private String tags;
    private List<GlobalAchievementDto> globalAchievements;
    private List<String> categories;

    public GameDto() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImgIconUrl() {
        return imgIconUrl;
    }

    public void setImgIconUrl(String imgIconUrl) {
        this.imgIconUrl = imgIconUrl;
    }

    public String getImgLogoUrl() {
        return imgLogoUrl;
    }

    public void setImgLogoUrl(String imgLogoUrl) {
        this.imgLogoUrl = imgLogoUrl;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getInitialPrice() {
        return initialPrice;
    }

    public void setInitialPrice(Integer initialPrice) {
        this.initialPrice = initialPrice;
    }

    public Integer getDiscount() {
        return discount;
    }

    public void setDiscount(Integer discount) {
        this.discount = discount;
    }

    public String getOwners() {
        return owners;
    }

    public void setOwners(String owners) {
        this.owners = owners;
    }

    public Integer getPositiveReviews() {
        return positiveReviews;
    }

    public void setPositiveReviews(Integer positiveReviews) {
        this.positiveReviews = positiveReviews;
    }

    public Integer getNegativeReviews() {
        return negativeReviews;
    }

    public void setNegativeReviews(Integer negativeReviews) {
        this.negativeReviews = negativeReviews;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public List<GlobalAchievementDto> getGlobalAchievements() {
        return globalAchievements;
    }

    public void setGlobalAchievements(List<GlobalAchievementDto> globalAchievements) {
        this.globalAchievements = globalAchievements;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
