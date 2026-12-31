package com.jecelyin.common.adapter;

import android.support.v4.view.PagerAdapter;
import android.view.View;
import android.view.ViewGroup;

import com.jecelyin.common.utils.L;

public abstract class ViewPagerAdapter extends PagerAdapter
{
    private View mCurrentPrimaryItem;

    public abstract View getView(int position, ViewGroup pager);

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == object;
    }

    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        View view = getView(position, container);

        if (view != mCurrentPrimaryItem) {
            view.setVisibility(View.INVISIBLE);
        }

        container.addView(view);

        return view;
    }

    @Override
    public void setPrimaryItem(ViewGroup container, int position, Object object) {
        super.setPrimaryItem(container, position, object);

        View view = (View) object;
        if (view != mCurrentPrimaryItem) {
            if (mCurrentPrimaryItem != null) {
                mCurrentPrimaryItem.setVisibility(View.INVISIBLE);
            }
            if (view != null) {
                view.setVisibility(View.VISIBLE);
            }
            mCurrentPrimaryItem = view;
        }
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object view) {
        L.d("remove page %d", position);
        if (mCurrentPrimaryItem == view)
            mCurrentPrimaryItem = null;
        container.removeView((View) view);
    }
}
