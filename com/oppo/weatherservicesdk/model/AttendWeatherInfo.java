package com.oppo.weatherservicesdk.model;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public class AttendWeatherInfo implements Parcelable {
    public static final Parcelable.Creator<AttendWeatherInfo> CREATOR = new Parcelable.Creator<AttendWeatherInfo>() { // from class: com.oppo.weatherservicesdk.model.AttendWeatherInfo.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AttendWeatherInfo createFromParcel(Parcel parcel) {
            return new AttendWeatherInfo(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public AttendWeatherInfo[] newArray(int i) {
            return new AttendWeatherInfo[i];
        }
    };
    private static final String TAG = "AttendWeatherInfo";
    private String mAQI;
    private String mAQILevel;
    private long mCityId;
    private String mCityName;
    private String mCurrentTemp;
    private int mCurrentWeatherId;
    private String mCurrentWeatherName;
    private int mDayTemp;
    private String mDayWeather;
    private boolean mIsLocationCity;
    private boolean mIsTempShowAsCelsius;
    private int mNightTemp;
    private String mPM25;
    private long mSunRiseMills;
    private long mSunSetMills;
    private float mTimeZone;
    private int mWarnLevel;
    private String mWarnTitle;
    private int mWeatherId;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public AttendWeatherInfo() {
    }

    public AttendWeatherInfo(Parcel parcel) {
        readFromParcel(parcel);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(this.mWeatherId);
        parcel.writeInt(this.mNightTemp);
        parcel.writeInt(this.mDayTemp);
        parcel.writeString(this.mCurrentTemp);
        parcel.writeString(this.mDayWeather);
        parcel.writeString(this.mAQILevel);
        parcel.writeString(this.mAQI);
        parcel.writeString(this.mPM25);
        parcel.writeString(this.mWarnTitle);
        parcel.writeInt(this.mWarnLevel);
        parcel.writeLong(this.mSunRiseMills);
        parcel.writeLong(this.mSunSetMills);
        parcel.writeInt(this.mCurrentWeatherId);
        parcel.writeString(this.mCurrentWeatherName);
        parcel.writeLong(this.mCityId);
        parcel.writeFloat(this.mTimeZone);
        parcel.writeString(this.mCityName);
        parcel.writeBoolean(this.mIsTempShowAsCelsius);
        parcel.writeBoolean(isLocationCity());
    }

    public void readFromParcel(Parcel parcel) {
        this.mWeatherId = parcel.readInt();
        this.mNightTemp = parcel.readInt();
        this.mDayTemp = parcel.readInt();
        this.mCurrentTemp = parcel.readString();
        this.mDayWeather = parcel.readString();
        this.mAQILevel = parcel.readString();
        this.mAQI = parcel.readString();
        this.mPM25 = parcel.readString();
        this.mWarnTitle = parcel.readString();
        this.mWarnLevel = parcel.readInt();
        this.mSunRiseMills = parcel.readLong();
        this.mSunSetMills = parcel.readLong();
        this.mCurrentWeatherId = parcel.readInt();
        this.mCurrentWeatherName = parcel.readString();
        this.mCityId = parcel.readLong();
        this.mTimeZone = parcel.readFloat();
        this.mCityName = parcel.readString();
        this.mIsTempShowAsCelsius = parcel.readBoolean();
        this.mIsLocationCity = parcel.readBoolean();
    }

    public void setWeatherId(int i) {
        this.mWeatherId = i;
    }

    public int getWeatherId() {
        return this.mWeatherId;
    }

    public int getNightTemp() {
        return this.mNightTemp;
    }

    public void setNightTemp(int i) {
        this.mNightTemp = i;
    }

    public int getDayTemp() {
        return this.mDayTemp;
    }

    public void setDayTemp(int i) {
        this.mDayTemp = i;
    }

    public String getCurrentTemp() {
        return this.mCurrentTemp;
    }

    public void setCurrentTemp(String str) {
        this.mCurrentTemp = str;
    }

    public String getDayWeather() {
        return this.mDayWeather;
    }

    public void setDayWeather(String str) {
        this.mDayWeather = str;
    }

    public String getAQILevel() {
        return this.mAQILevel;
    }

    public void setAQILevel(String str) {
        this.mAQILevel = str;
    }

    public String getAQI() {
        return this.mAQI;
    }

    public void setAQI(String str) {
        this.mAQI = str;
    }

    public String getPM25() {
        return this.mPM25;
    }

    public void setPM25(String str) {
        this.mPM25 = str;
    }

    public String getWarnTitle() {
        return this.mWarnTitle;
    }

    public void setWarnTitle(String str) {
        this.mWarnTitle = str;
    }

    public int getWarnLevel() {
        return this.mWarnLevel;
    }

    public void setWarnLevel(int i) {
        this.mWarnLevel = i;
    }

    public long getSunRiseMills() {
        return this.mSunRiseMills;
    }

    public void setSunRiseMills(long j) {
        this.mSunRiseMills = j;
    }

    public long getSunSetMills() {
        return this.mSunSetMills;
    }

    public void setSunSetMills(long j) {
        this.mSunSetMills = j;
    }

    public int getCurrentWeatherId() {
        return this.mCurrentWeatherId;
    }

    public void setCurrentWeatherId(int i) {
        this.mCurrentWeatherId = i;
    }

    public String getCurrentWeatherName() {
        return this.mCurrentWeatherName;
    }

    public void setCurrentWeatherName(String str) {
        this.mCurrentWeatherName = str;
    }

    public long getCityId() {
        return this.mCityId;
    }

    public void setCityId(long j) {
        this.mCityId = j;
    }

    public float getTimeZone() {
        return this.mTimeZone;
    }

    public void setTimeZone(float f) {
        this.mTimeZone = f;
    }

    public String getCityName() {
        return this.mCityName;
    }

    public void setCityName(String str) {
        this.mCityName = str;
    }

    public boolean isTempShowAsCelsius() {
        return this.mIsTempShowAsCelsius;
    }

    public void setTempShowAsCelsius(boolean z) {
        this.mIsTempShowAsCelsius = z;
    }

    public boolean isLocationCity() {
        return this.mIsLocationCity;
    }

    public void setLocationCity(boolean z) {
        this.mIsLocationCity = z;
    }

    public String toString() {
        return "AttendWeatherInfo{mWeatherId=" + this.mWeatherId + ", mNightTemp=" + this.mNightTemp + ", mDayTemp=" + this.mDayTemp + ", mCurrentTemp='" + this.mCurrentTemp + "', mDayWeather='" + this.mDayWeather + "', mAQILevel='" + this.mAQILevel + "', mAQI='" + this.mAQI + "', mPM25='" + this.mPM25 + "', mWarnTitle='" + this.mWarnTitle + "', mWarnLevel=" + this.mWarnLevel + ", mSunRiseMills=" + this.mSunRiseMills + ", mSunSetMills=" + this.mSunSetMills + ", mCurrentWeatherId=" + this.mCurrentWeatherId + ", mCurrentWeatherName='" + this.mCurrentWeatherName + "', mCityId=" + this.mCityId + ", mTimeZone=" + this.mTimeZone + ", mIsTempShowAsCelsius=" + this.mIsTempShowAsCelsius + ", mCityName='" + this.mCityName + "', mIsLocationCity=" + this.mIsLocationCity + '}';
    }
}
