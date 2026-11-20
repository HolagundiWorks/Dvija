package com.paperdesk.launcher.ui

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.switchmaterial.SwitchMaterial
import com.paperdesk.launcher.R
import com.paperdesk.launcher.data.OnboardingRepository
import com.paperdesk.launcher.data.SettingsStore
import com.paperdesk.launcher.onboarding.ActivityId
import com.paperdesk.launcher.onboarding.Ashrama
import com.paperdesk.launcher.onboarding.OnboardingDraft
import com.paperdesk.launcher.onboarding.OnboardingStep
import com.paperdesk.launcher.onboarding.OnboardingViewModel
import com.paperdesk.launcher.onboarding.PaddhatiStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Seven-step onboarding wizard (Views, portrait). Used on first run and from Settings → Daily Routine.
 * The draft lives in [OnboardingViewModel]; the profile is written only by Finish.
 */
class OnboardingFragment : Fragment() {

    private val vm: OnboardingViewModel by viewModels()
    private lateinit var progress: LinearProgressIndicator
    private lateinit var title: TextView
    private lateinit var body: FrameLayout
    private lateinit var errorText: TextView
    private lateinit var back: MaterialButton
    private lateinit var skip: MaterialButton
    private lateinit var cont: MaterialButton
    private lateinit var finish: MaterialButton
    private var finishing = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val pad = (16 * density).toInt()
        val root = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }
        progress = LinearProgressIndicator(ctx).apply { max = OnboardingStep.entries.size }
        root.addView(progress, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        title = TextView(ctx).apply {
            setTextAppearance(R.style.TextAppearance_DS_Title)
            setPadding(0, pad, 0, pad / 2)
        }
        root.addView(title)
        val scroll = ScrollView(ctx)
        body = FrameLayout(ctx)
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        errorText = TextView(ctx).apply {
            setTextColor(ContextCompat.getColor(ctx, R.color.md_theme_error))
            visibility = View.GONE
        }
        root.addView(errorText)
        val nav = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        back = MaterialButton(ctx, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
            text = "Back"; minHeight = (48 * density).toInt()
            setOnClickListener { vm.back(); render() }
        }
        skip = MaterialButton(ctx, null, com.google.android.material.R.attr.borderlessButtonStyle).apply {
            text = "Skip"; minHeight = (48 * density).toInt()
            setOnClickListener { skipStep() }
        }
        cont = MaterialButton(ctx).apply {
            text = "Continue"; minHeight = (48 * density).toInt()
            setOnClickListener { continueStep() }
        }
        finish = MaterialButton(ctx).apply {
            text = "Finish"; minHeight = (48 * density).toInt()
            setOnClickListener { doFinish() }
        }
        nav.addView(back)
        nav.addView(skip)
        nav.addView(cont)
        nav.addView(finish)
        root.addView(nav)
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        PagePalette.apply(view, "settings")
        val ctx = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            // Editing an existing profile (Settings → Daily Routine): start from the saved answers.
            if (!vm.seeded) {
                val saved = withContext(Dispatchers.IO) { OnboardingRepository(ctx).profile() }
                if (saved != null) {
                    vm.seed(OnboardingDraft(
                        ashrama = saved.ashrama,
                        paddhatiStatus = saved.paddhatiStatus,
                        paddhatiId = saved.paddhatiId,
                        tracked = saved.tracked,
                        remindersEnabled = saved.remindersEnabled,
                        japaGoal = saved.japaGoal,
                    ))
                } else {
                    vm.seeded = true
                }
            }
            render()
        }
    }

    private fun render() {
        if (!isAdded || view == null) return
        val step = vm.step.value
        val index = OnboardingStep.entries.indexOf(step)
        progress.setProgressCompat(index + 1, true)
        title.text = "${index + 1} of ${OnboardingStep.entries.size} · ${stepTitle(step)}"
        body.removeAllViews()
        body.addView(buildBody(step))
        errorText.visibility = View.GONE
        back.visibility = if (index == 0) View.INVISIBLE else View.VISIBLE
        val last = step == OnboardingStep.REVIEW
        val optional = step in setOf(OnboardingStep.PADDHATI, OnboardingStep.OBSERVANCES, OnboardingStep.REMINDERS_GOALS)
        skip.visibility = if (optional) View.VISIBLE else View.GONE
        cont.visibility = if (last) View.GONE else View.VISIBLE
        finish.visibility = if (last) View.VISIBLE else View.GONE
        finish.isEnabled = !finishing
    }

    private fun stepTitle(step: OnboardingStep): String = when (step) {
        OnboardingStep.WELCOME -> "Welcome"
        OnboardingStep.ASHRAMA -> "Ashrama"
        OnboardingStep.PADDHATI -> "Ritual paddhati"
        OnboardingStep.ACTIVITIES -> "Activities to track"
        OnboardingStep.OBSERVANCES -> "Household observances"
        OnboardingStep.REMINDERS_GOALS -> "Reminders and goals"
        OnboardingStep.REVIEW -> "Review"
    }

    private fun note(text: String) = TextView(requireContext()).apply {
        this.text = text
        setPadding(0, 0, 0, (12 * resources.displayMetrics.density).toInt())
    }

    private fun buildBody(step: OnboardingStep): View {
        val ctx = requireContext()
        val column = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val draft = vm.draft.value
        when (step) {
            OnboardingStep.WELCOME -> {
                column.addView(note(
                    "Madhva Dvija keeps your daily practice record on this device. It works offline, and no login is needed."))
                column.addView(note(
                    "The app tracks what you do. It does not set your ritual procedure, eligibility, counts or timing. " +
                        "Your Guru and family tradition decide those."))
            }
            OnboardingStep.ASHRAMA -> {
                column.addView(note("Choose the ashrama that applies to you. It affects suggested categories, not eligibility."))
                val group = RadioGroup(ctx)
                val options = listOf(
                    Ashrama.BRAHMACHARI to "Brahmachari",
                    Ashrama.GRIHASTHA to "Grihastha",
                    Ashrama.OTHER to "Other / custom",
                )
                options.forEach { (value, label) ->
                    group.addView(RadioButton(ctx).apply {
                        text = label
                        id = View.generateViewId()
                        isChecked = draft.ashrama == value
                        setOnClickListener { vm.update { it.copy(ashrama = value) }; errorText.visibility = View.GONE }
                    })
                }
                column.addView(group)
            }
            OnboardingStep.PADDHATI -> {
                column.addView(note(
                    "Not selected yet is the default, and you can skip. No procedure is shown until a paddhati " +
                        "has a verified source."))
                val group = RadioGroup(ctx)
                group.addView(RadioButton(ctx).apply {
                    text = "Not selected yet"
                    isChecked = draft.paddhatiStatus == PaddhatiStatus.NOT_SET
                    setOnClickListener { vm.update { it.copy(paddhatiStatus = PaddhatiStatus.NOT_SET, paddhatiId = null) } }
                })
                // No verified paddhati source is installed yet, so these cannot be selected.
                listOf("Guru / family-prescribed", "Custom verified reference").forEach { label ->
                    group.addView(RadioButton(ctx).apply {
                        text = "$label (no verified source installed yet)"
                        isEnabled = false
                    })
                }
                column.addView(group)
            }
            OnboardingStep.ACTIVITIES -> {
                column.addView(note(
                    "All five are on to start. Sandhyavandana is tracked as three sessions: Pratah, Madhyahnika and Sayam, " +
                        "each logged separately. Enabled means tracked, not prescribed for you."))
                listOf(
                    ActivityId.SANDHYA to "Sandhyavandana (always on)",
                    ActivityId.PUJA to "Deva Puja",
                    ActivityId.JAPA to "Japa",
                    ActivityId.SVADHYAYA to "Svadhyaya",
                    ActivityId.STOTRA to "Stotra Pathana",
                ).forEach { (activity, label) ->
                    column.addView(checkBox(label, activity in draft.tracked, enabled = activity != ActivityId.SANDHYA) { on ->
                        vm.update { it.withTracked(activity, on) }
                    })
                }
            }
            OnboardingStep.OBSERVANCES -> {
                if (draft.ashrama == Ashrama.GRIHASTHA) {
                    column.addView(note(
                        "Optional household observances. All are off, and none is set as an obligation. " +
                            "Turn one on only if it applies to your household."))
                    listOf(
                        ActivityId.NAIVEDYA to "Naivedya",
                        ActivityId.VAISHVADEVA to "Vaishvadeva",
                        ActivityId.BRAHMA_YAJNA to "Brahma Yajna",
                        ActivityId.PANCHA_MAHAYAJNA to "Pancha Mahayajna",
                    ).forEach { (activity, label) ->
                        column.addView(checkBox(label, activity in draft.tracked, enabled = true) { on ->
                            vm.update { it.withTracked(activity, on) }
                        })
                    }
                } else {
                    column.addView(note(
                        "Household observances are offered for the Grihastha ashrama. You can add them later in Settings."))
                }
            }
            OnboardingStep.REMINDERS_GOALS -> {
                column.addView(note(
                    "Reminders are local and stay off until you turn them on. Notification permission is asked only then."))
                column.addView(SwitchMaterial(ctx).apply {
                    text = "Local reminders"
                    isChecked = draft.remindersEnabled
                    setOnCheckedChangeListener { _, on -> vm.update { it.copy(remindersEnabled = on) } }
                })
                column.addView(note("Optional personal Japa goal. Your own target, not a religious requirement."))
                column.addView(EditText(ctx).apply {
                    hint = "Daily Japa goal (leave empty for none)"
                    inputType = InputType.TYPE_CLASS_NUMBER
                    setText(draft.japaGoal?.toString() ?: "")
                    addTextChangedListener(object : android.text.TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
                        override fun afterTextChanged(s: android.text.Editable?) {
                            val goal = s?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.toLongOrNull()
                            vm.update { it.copy(japaGoal = goal) }
                        }
                    })
                })
            }
            OnboardingStep.REVIEW -> {
                column.addView(note("Ashrama: ${draft.ashrama?.let { ashramaLabel(it) } ?: "not chosen"}"))
                column.addView(note("Paddhati: ${if (draft.paddhatiStatus == PaddhatiStatus.NOT_SET) "not selected" else "selected"}"))
                column.addView(note("Tracked: ${draft.tracked.joinToString { activityLabel(it) }}"))
                column.addView(note("Reminders: ${if (draft.remindersEnabled) "on" else "off"}"))
                column.addView(note("Japa goal: ${draft.japaGoal?.toString() ?: "none"}"))
            }
        }
        return column
    }

    private fun checkBox(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) =
        CheckBox(requireContext()).apply {
            text = label
            isChecked = checked
            isEnabled = enabled
            minHeight = (48 * resources.displayMetrics.density).toInt()
            setOnCheckedChangeListener { _, on -> onChange(on) }
        }

    private fun ashramaLabel(a: Ashrama) = when (a) {
        Ashrama.BRAHMACHARI -> "Brahmachari"
        Ashrama.GRIHASTHA -> "Grihastha"
        Ashrama.OTHER -> "Other / custom"
    }

    private fun activityLabel(a: ActivityId) = when (a) {
        ActivityId.SANDHYA -> "Sandhyavandana"
        ActivityId.PUJA -> "Deva Puja"
        ActivityId.JAPA -> "Japa"
        ActivityId.SVADHYAYA -> "Svadhyaya"
        ActivityId.STOTRA -> "Stotra Pathana"
        ActivityId.NAIVEDYA -> "Naivedya"
        ActivityId.VAISHVADEVA -> "Vaishvadeva"
        ActivityId.BRAHMA_YAJNA -> "Brahma Yajna"
        ActivityId.PANCHA_MAHAYAJNA -> "Pancha Mahayajna"
    }

    private fun continueStep() {
        if (!vm.next()) {
            errorText.text = "Choose an ashrama to continue."
            errorText.visibility = View.VISIBLE
            return
        }
        render()
    }

    private fun skipStep() {
        // Skipping keeps the defaults for the step: paddhati NOT_SET, observances off, reminders and goal empty.
        vm.next()
        render()
    }

    private fun doFinish() {
        val draft = vm.draft.value.normalized()
        if (!draft.canFinish) {
            errorText.text = "Choose an ashrama before finishing."
            errorText.visibility = View.VISIBLE
            return
        }
        // Double taps: the button is disabled and the repository finish is idempotent.
        finishing = true
        finish.isEnabled = false
        val ctx = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val repo = OnboardingRepository(ctx)
                val now = System.currentTimeMillis()
                if (repo.profile() == null) repo.finish(draft, now) else repo.updateProfile(draft, now)
                // Keep the dashboard's routine record and the first-run flag in step with the profile.
                val settings = SettingsStore(ctx)
                settings.saveRoutine(
                    ashrama = draft.ashrama!!.name.lowercase(),
                    paddhati = if (draft.paddhatiStatus == PaddhatiStatus.NOT_SET) "none" else "selected",
                    activities = draft.tracked.map { it.name.lowercase() },
                )
                settings.setOnboardingFinished()
            }
            (activity as? PageNavigator)?.navigateTo("dashboard")
        }
    }
}
