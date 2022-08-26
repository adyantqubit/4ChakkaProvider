package com.movinggoods.partner.ui.activity.profile;

import android.widget.Toast;

import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.data.network.model.UserResponse;

public class ProfileStatusCheck extends BaseActivity implements ProfileIView {
    ProfilePresenter presenter=new ProfilePresenter();
    @Override
    public int getLayoutId() {
        return 0;
    }

    @Override
    public void initView() {
        presenter.getProfile();
    }

    @Override
    public void onSuccess(UserResponse user) {
        Toast.makeText(this, "got user", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onSuccessUpdate(UserResponse object) {

    }

    @Override
    public void onSuccessPhoneNumber(Object object) {

    }

    @Override
    public void onVerifyPhoneNumberError(Throwable e) {

    }

    @Override
    public void onSuccess(TripResponse tripResponse) {

    }
}
