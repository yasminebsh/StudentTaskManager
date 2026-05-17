package com.student.taskmanager.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.student.taskmanager.R;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private final Context context;

    private final int[] icons = {
            R.drawable.ic_tasks_onboard,
            R.drawable.ic_reminder_onboard,
            R.drawable.ic_stats_onboard,
            R.drawable.ic_team_onboard
    };

    private final String[] titles = {
            "Gérez vos tâches",
            "Rappels intelligents",
            "Suivez vos progrès",
            "Travail en binôme"
    };

    private final String[] descriptions = {
            "Organisez tous vos devoirs, examens et projets en un seul endroit. Ne ratez plus jamais une échéance.",
            "Recevez des notifications automatiques avant chaque échéance. Configurez vos rappels selon vos besoins.",
            "Visualisez votre productivité avec des statistiques détaillées par catégorie et par période.",
            "Assignez des tâches à votre binôme et suivez l'avancement de votre travail collaboratif."
    };

    public OnboardingAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_onboarding, parent, false);
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        holder.ivIcon.setImageResource(icons[position]);
        holder.tvTitle.setText(titles[position]);
        holder.tvDescription.setText(descriptions[position]);
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvDescription;

        OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_onboarding_icon);
            tvTitle = itemView.findViewById(R.id.tv_onboarding_title);
            tvDescription = itemView.findViewById(R.id.tv_onboarding_description);
        }
    }
}
