package color.support.v4.view;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

/* JADX INFO: loaded from: classes.dex */
public abstract class ColorFragmentStatePagerAdapter extends FragmentStatePagerAdapter {
    public int getPageIcon(int i) {
        return 0;
    }

    public ColorFragmentStatePagerAdapter(@NonNull FragmentManager fragmentManager) {
        super(fragmentManager);
    }
}
