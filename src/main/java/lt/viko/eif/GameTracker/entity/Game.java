package lt.viko.eif.GameTracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @Column(name = "Game_ID", nullable = false)
    private Integer id;

    @Size(max = 255)
    @NotNull
    @Column(name = "Title", nullable = false)
    private String title;

    @Size(max = 100)
    @Column(name = "Developer", length = 100)
    private String developer;

    @Size(max = 100)
    @Column(name = "Publisher", length = 100)
    private String publisher;

    @Size(max = 50)
    @Column(name = "Release_date", length = 50)
    private String releaseDate;

    @Size(max = 100)
    @Column(name = "Genre", length = 100)
    private String genre;

    @Lob
    @Column(name = "description")
    private String description;

    @Size(max = 255)
    @Column(name = "Img_icon_url")
    private String imgIconUrl;

    @Size(max = 255)
    @Column(name = "Img_logo_url")
    private String imgLogoUrl;

    @ColumnDefault("0")
    @Column(name = "Price")
    private Integer price;

    @ColumnDefault("0")
    @Column(name = "Initial_price")
    private Integer initialPrice;

    @ColumnDefault("0")
    @Column(name = "Discount")
    private Integer discount;

    @Size(max = 50)
    @Column(name = "Owners", length = 50)
    private String owners;

    @ColumnDefault("0")
    @Column(name = "Positive_reviews")
    private Integer positiveReviews;

    @ColumnDefault("0")
    @Column(name = "Negative_reviews")
    private Integer negativeReviews;

    @Lob
    @Column(name = "tags")
    private String tags;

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

}