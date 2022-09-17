package com.movinggoods.partner.ui.activity.social;
/**
 * Created by- Ashish on 16-09-2022
 * Issue No- 4CH-E02
 * Reason- implementing google oauth on driver apk
 */
import com.google.gson.JsonObject;
import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Token;
import com.movinggoods.partner.data.network.model.User;


public interface SocialIView extends MvpView {
    void onSuccess(User token);
    void onEmailSuccess(JsonObject msg);
    void onError(Throwable e);
}
