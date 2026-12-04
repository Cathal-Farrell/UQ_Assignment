package com.example.uq_assignment;

import android.content.Context;
import android.database.DataSetObserver;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.TextView;

import org.w3c.dom.Text;

import java.util.List;

// ExpandableList code sampled from https://www.w3reference.com/blog/android-expandablelistview-example-tutorial/
// Original was in Kotlin, I translated to Java
public class ExpandableListAdapter implements android.widget.ExpandableListAdapter {

    private Context context;
    private List<Category> categories;

    @Override
    public Object getGroup(int groupPosition) {return categories.get(groupPosition);}
    @Override
    public int getGroupCount() {return categories.size();}
    @Override
    public long getGroupId(int groupPosition) {return 0;}


    @Override
    public Object getChild(int groupPosition, int childPosition) {return categories.get(groupPosition).items.get(childPosition);}
    @Override
    public int getChildrenCount(int groupPosition) {return categories.get(groupPosition).items.size();}
    @Override
    public long getChildId(int groupPosition, int childPosition) {return 0;}


    private class GroupViewHolder {
        TextView tvGroupName;
        ImageView ivArrow;

        GroupViewHolder(TextView tvGroupName, ImageView ivArrow) {
            this.tvGroupName = tvGroupName;
            this.ivArrow = ivArrow;
        }
    }

    private class ChildViewHolder {
        TextView tvChildName;
        TextView tvChildDate;
        TextView tvChildDescription;

        ChildViewHolder(TextView tvChildName, TextView tvChildDate, TextView tvChildDescription) {
            this.tvChildName = tvChildName;
            this.tvChildDate = tvChildDate;
            this.tvChildDescription = tvChildDescription;
        }
    }

    @Override
    public boolean hasStableIds() {return true;}


    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        GroupViewHolder groupViewHolder;
        View view;

        if (convertView == null) {
            // Inflate new group layout
            view = View.inflate(context, R.layout.list_category, parent);

            // Initialize ViewHolder
            groupViewHolder = new GroupViewHolder(
                    view.findViewById(R.id.tvGroupName),
                    view.findViewById(R.id.ivArrow)
            );

            view.setTag(groupViewHolder);
        }
        else {
            // Reuse existing view
            view = convertView;
            groupViewHolder = (GroupViewHolder) view.getTag();
        }

        // Bind data to group views
        Category category = (Category) getGroup(groupPosition);
        groupViewHolder.tvGroupName.setText(category.name);

        // Update arrow icon based on expansion state
        groupViewHolder.ivArrow.setImageResource(isExpanded ? R.drawable.ic_expand_arrow : R.drawable.ic_collapse_arrow);

        return view;
    }
    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        ChildViewHolder childViewHolder;
        View view;

        if (convertView == null) {
            // Inflate new child layout
            view = View.inflate(context, R.layout.list_item, parent);

            // Initialize ViewHolder
            childViewHolder = new ChildViewHolder(
                    view.findViewById(R.id.tvChildName),
                    view.findViewById(R.id.tvChildDate),
                    view.findViewById(R.id.tvChildDescription)
            );

            view.setTag(childViewHolder);
        }
        else {
            view = convertView;
            childViewHolder = (ChildViewHolder) view.getTag();
        }

        // Bind data to child views
        Item item = (Item) getChild(groupPosition, childPosition);
        childViewHolder.tvChildName.setText(item.title);
        childViewHolder.tvChildDate.setText(item.date);
        childViewHolder.tvChildDescription.setText(item.desc);

        return view;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }



    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public long getCombinedChildId(long groupId, long childId) {
        return 0;
    }

    @Override
    public long getCombinedGroupId(long groupId) {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public void onGroupCollapsed(int groupPosition) {

    }

    @Override
    public void onGroupExpanded(int groupPosition) {

    }

    @Override
    public void registerDataSetObserver(DataSetObserver observer) {

    }

    @Override
    public void unregisterDataSetObserver(DataSetObserver observer) {

    }
}
