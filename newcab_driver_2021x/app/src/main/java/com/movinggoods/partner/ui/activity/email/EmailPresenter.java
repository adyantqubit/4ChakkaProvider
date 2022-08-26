package com.movinggoods.partner.ui.activity.email;

import com.movinggoods.partner.base.BasePresenter;
import com.movinggoods.partner.data.network.APIClient;

import java.util.HashMap;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class EmailPresenter<V extends EmailIView> extends BasePresenter<V> implements EmailIPresenter<V> {

    @Override
    public void login(HashMap<String, Object> obj) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .login(obj)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }

/*    @Override
    public void forgot(HashMap<String, Object> obj) {
        getCompositeDisposable().add(APIClient
                .getAPIClient()
                .forgotPassword(obj)
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(getMvpView()::onSuccess, getMvpView()::onError));
    }*/

    @Override
    public void forgotPassword(String mobile) {

        getCompositeDisposable().add(APIClient.getAPIClient().forgotPassword(mobile)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(object -> getMvpView().onSuccess(object),
                        throwable -> getMvpView().onError(throwable)));
    }

    @Override
    public void forgotPassword1(String email) {

        getCompositeDisposable().add(APIClient.getAPIClient().forgotPassword1(email)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(object1 -> getMvpView().onSuccess(object1),
                        throwable -> getMvpView().onError(throwable)));
    }

}
