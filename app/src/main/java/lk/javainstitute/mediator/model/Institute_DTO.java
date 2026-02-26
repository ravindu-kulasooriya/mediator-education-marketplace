package lk.javainstitute.mediator.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Institute_DTO implements Parcelable {
    private String id;
    private String name;
    private double rating;

    public Institute_DTO() {}

    protected Institute_DTO(Parcel in) {
        id = in.readString();
        name = in.readString();
        rating = in.readDouble();
    }

    public static final Creator<Institute_DTO> CREATOR = new Creator<Institute_DTO>() {
        @Override
        public Institute_DTO createFromParcel(Parcel in) {
            return new Institute_DTO(in);
        }

        @Override
        public Institute_DTO[] newArray(int size) {
            return new Institute_DTO[size];
        }
    };

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeString(id);
        parcel.writeString(name);
        parcel.writeDouble(rating);
    }
}
