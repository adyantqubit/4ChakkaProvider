package com.movinggoods.partner.ui.activity.social;
/**
 * Created by- Ashish on 16-09-2022
 * Issue No- 4CH-E02
 * Reason- implementing google oauth on driver apk
 */
import com.movinggoods.partner.base.BasePresenter;
import com.movinggoods.partner.data.network.APIClient;

import java.util.HashMap;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;


public class SocialPresenter<V extends SocialIView> extends BasePresenter<V> implements SocialIPresenter<V> {
//    @Override
//    public void socialsignin(HashMap<String, Object> obj) {
//
//        getCompositeDisposable().add(APIClient.getAPIClient().socialsignin(obj)
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribeOn(Schedulers.io())
//                .subscribe(token -> getMvpView().onSuccess(token),
//                        throwable -> getMvpView().onError(throwable)));
//    }

    @Override
    public void socialsignin(HashMap<String, Object> obj) {
        getCompositeDisposable().add(APIClient.getAPIClient().socialsignin(obj)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

    @Override
    public void checkEmailExists(String email) {
        getCompositeDisposable().add(APIClient.getAPIClient().checkEmailExists(email)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(JsonObject-> getMvpView().onEmailSuccess(JsonObject),
                        throwable -> getMvpView().onError(throwable)));
    }
}
