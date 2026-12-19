package com.example.domain

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

data class PhysiologySection(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val tagRes: Int,
    @StringRes val summaryRes: Int,
    @StringRes val metricsRes: Int,
    @StringRes val detailRes: Int,
    @StringRes val evidenceNoteRes: Int,
    val icon: ImageVector
)

data class WarmupStep(
    val index: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int
)

object PhysiologyData {

    val sections: List<PhysiologySection> = listOf(
        PhysiologySection(
            id = "biomechanics",
            titleRes = R.string.phys_s1_title,
            tagRes = R.string.phys_s1_tag,
            summaryRes = R.string.phys_s1_body,
            metricsRes = R.string.phys_s1_metrics,
            detailRes = R.string.phys_s1_detail,
            evidenceNoteRes = R.string.phys_s1_myth,
            icon = Icons.Default.Architecture
        ),
        PhysiologySection(
            id = "bioenergetics",
            titleRes = R.string.phys_s2_title,
            tagRes = R.string.phys_s2_tag,
            summaryRes = R.string.phys_s2_body,
            metricsRes = R.string.phys_s2_metrics,
            detailRes = R.string.phys_s2_detail,
            evidenceNoteRes = R.string.phys_s2_myth,
            icon = Icons.Default.Bolt
        ),
        PhysiologySection(
            id = "hypertrophy",
            titleRes = R.string.phys_s3_title,
            tagRes = R.string.phys_s3_tag,
            summaryRes = R.string.phys_s3_body,
            metricsRes = R.string.phys_s3_metrics,
            detailRes = R.string.phys_s3_detail,
            evidenceNoteRes = R.string.phys_s3_myth,
            icon = Icons.Default.FitnessCenter
        ),
        PhysiologySection(
            id = "nervous_system",
            titleRes = R.string.phys_s4_title,
            tagRes = R.string.phys_s4_tag,
            summaryRes = R.string.phys_s4_body,
            metricsRes = R.string.phys_s4_metrics,
            detailRes = R.string.phys_s4_detail,
            evidenceNoteRes = R.string.phys_s4_myth,
            icon = Icons.Default.Psychology
        ),
        PhysiologySection(
            id = "recovery",
            titleRes = R.string.phys_s5_title,
            tagRes = R.string.phys_s5_tag,
            summaryRes = R.string.phys_s5_body,
            metricsRes = R.string.phys_s5_metrics,
            detailRes = R.string.phys_s5_detail,
            evidenceNoteRes = R.string.phys_s5_myth,
            icon = Icons.Default.Bedtime
        )
    )

    val warmupSteps: List<WarmupStep> = listOf(
        WarmupStep(0, R.string.warmup_step_wrists, R.string.warmup_step_wrists_desc),
        WarmupStep(1, R.string.warmup_step_scapula, R.string.warmup_step_scapula_desc),
        WarmupStep(2, R.string.warmup_step_cuff, R.string.warmup_step_cuff_desc)
    )
}
