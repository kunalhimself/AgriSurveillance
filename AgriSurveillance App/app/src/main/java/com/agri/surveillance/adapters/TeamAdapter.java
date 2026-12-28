package com.agri.surveillance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.agri.surveillance.R;
import com.agri.surveillance.models.TeamMember;
import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {

    Context context;
    List<TeamMember> teamList;

    public TeamAdapter(Context context, List<TeamMember> teamList) {
        this.context = context;
        this.teamList = teamList;
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_team, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        TeamMember member = teamList.get(position);
        holder.tvPosition.setText(member.getPosition());
        holder.tvTeamName.setText(member.getName());
        holder.tvTeamRole.setText(member.getRole());
        holder.tvContribution.setText(member.getContribution());

        if (member.getImageRes() != 0) {
            holder.ivTeamPhoto.setImageResource(member.getImageRes());
        }
    }

    @Override
    public int getItemCount() { return teamList.size(); }

    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        TextView tvPosition, tvTeamName, tvTeamRole, tvContribution;
        ImageView ivTeamPhoto;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPosition = itemView.findViewById(R.id.tvPosition);
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvTeamRole = itemView.findViewById(R.id.tvTeamRole);
            tvContribution = itemView.findViewById(R.id.tvContribution);
            ivTeamPhoto = itemView.findViewById(R.id.ivTeamPhoto);
        }
    }
}