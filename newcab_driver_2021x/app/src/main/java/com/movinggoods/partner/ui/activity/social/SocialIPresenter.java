package com.movinggoods.partner.ui.activity.social;
/**
 * Created by- Ashish on 16-09-2022
 * Issue No- 4CH-E02
 * Reason- implementing google oauth on driver apk
 */
import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface SocialIPresenter<V extends SocialIView> extends MvpPresenter<V> {
    void socialsignin(HashMap<String, Object> obj);
    void checkEmailExists(String email);
}
