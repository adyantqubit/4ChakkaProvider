package com.movinggoods.partner.ui.activity.account;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.http.Part;
import retrofit2.http.PartMap;

public interface AccountIPresenter<V extends AccountIView> extends MvpPresenter<V> {


    void addAccount(@PartMap Map<String, String> params);
    void getAccount();
    void withdrawAmount(@PartMap Map<String, String> params);

}
