# BloomCycle — Design & Prototype Specification

**Document purpose:** This file is the implementation brief for recreating the BloomCycle prototype in Google Stitch from the supplied numbered reference images.

**Source of truth:** The supplied BloomCycle reference images are the visual authority. Reproduce their screens, hierarchy, component placement, labels, colors, typography, spacing, and navigation as closely as possible. Do not redesign, modernize, simplify, reinterpret, or add product features that are not visible in the references.

---

## 1. Non-negotiable instruction to Google Stitch

Build a coherent, clickable, mobile-first Android app prototype named **BloomCycle**.

Use the uploaded reference images as the primary and controlling design specification. The goal is to recreate the app shown in those images, not to create a new interpretation of a menstrual wellness app.

### Strict reference fidelity

1. Inspect every uploaded reference image before designing.
2. Treat the numbered images as the intended screen sequence.
3. If a screen has two files with suffixes such as `A` and `B` (for example, `09A` and `09B`), treat them as two visual references for the same screen concept. Compare both and preserve the differences that are actually visible. Do not silently discard either reference.
4. Do not invent screens, navigation destinations, fields, labels, buttons, charts, illustrations, settings, or workflows.
5. Do not replace visible labels with more polished wording. Preserve wording and capitalization from the relevant reference image.
6. Do not invent pricing, subscriptions, accounts, cloud services, integrations, medical claims, or permissions.
7. Do not make claims about clinical accuracy or health outcomes.
8. Do not substitute generic menstrual-tracking templates for the supplied BloomCycle layouts.
9. Do not use the generated reference images as flat, full-screen backgrounds. Recreate the interface as actual UI components so that controls and navigation can be interacted with.
10. Keep the same visual language across all screens. The app must feel like one product, not a collection of unrelated mockups.
11. Where reference images contain inconsistent example names, dates, ages, cycle numbers, or statistics, reproduce the content shown in the corresponding screen reference. Do not infer a new “correct” dataset or silently reconcile differences across images.
12. If a detail is not visible or supported by the references, leave it out rather than guessing.

**Priority order:** exact screen composition and visible content → consistent shared styling → functional prototype interactions → responsive behavior.

---

## 2. Product identity and visual direction

### Product name

**BloomCycle**

The references also use the descriptor **MENSTRUAL WELLNESS** beneath the BloomCycle wordmark on several screens. Preserve it wherever it appears in the corresponding reference.

### Visual direction

**Soft Sakura Pink** — a very soft, delicate, feminine pink visual identity with cherry-blossom / sakura botanical decoration.

The design should feel:
- Soft, calm, gentle, and reassuring.
- Clean and legible, not overly decorative.
- Feminine without sacrificing clarity.
- Premium and carefully spaced.
- Consistent from onboarding through the main app and settings.

### Color behavior

Use the reference images to sample and match the colors as closely as possible. The following are semantic color roles, not permission to introduce a new palette:

| Role | Required appearance |
|---|---|
| Main screen background | Very pale blush / near-white pink |
| Large card surfaces | Soft blush pink or pale pink-white |
| Selected controls | Clearer, stronger sakura / rose pink |
| Primary actions | Saturated but still soft rose-pink gradient or fill, as shown |
| Main headings | Deep berry / burgundy / rosewood |
| Body text | Deep muted burgundy or dark neutral for legibility |
| Borders and separators | Very light pink |
| Secondary decorative accents | Pale pink petals and flowers |
| Fertile-window indication | Soft green, only where shown |
| Phase-specific accents | Use only the colors shown in the relevant reference (including green, purple, and warm peach where present) |

Do not turn the whole interface into a saturated hot-pink design. The background and card surfaces must remain very light. Use the stronger pink for selected states, icons, emphasis, and primary buttons.

### Botanical decoration

- Use delicate sakura / cherry-blossom flowers, small petals, and restrained botanical branches in the same locations and scale as the references.
- Decorative elements must not cover text, controls, charts, or important information.
- Use floral decoration primarily around edges, corners, header areas, and lower screen edges as shown.
- Do not add unrelated illustrations, characters, mascots, or stock photography.
- Keep the decorative density similar to the relevant reference screen. Some screens are more decorated than others; do not force identical flower placement onto every page.

### Typography

The references use an elegant editorial serif for prominent headings and a clean sans-serif for body copy and controls.

- Use an elegant serif with a similar character for major page titles, section titles, and the BloomCycle wordmark.
- Use a highly legible sans-serif for body text, labels, field values, buttons, tabs, and navigation.
- Preserve the clear hierarchy between screen title, section title, card heading, field label, and supporting text.
- Do not use oversized typography that causes the page to overflow.
- Do not replace the editorial serif headings with a generic all-sans-serif design.

### Shape, borders, and elevation

- Cards are predominantly rounded rectangles with soft corners.
- Inputs, chips, buttons, and selection controls use rounded or pill-like shapes where shown.
- Borders are subtle and pale pink.
- Shadows are very soft and low contrast.
- Avoid harsh black borders, strong drop shadows, sharp corners, or heavy glassmorphism.
- Maintain the generous padding and separation visible in the references.

---

## 3. Device, layout, and responsive behavior

### Primary target

- Android smartphone.
- Pixel-style device presentation in the reference images.
- Portrait orientation.
- Mobile-first layout.

### Screen structure

- Recreate the actual app viewport, not a marketing website.
- Include an Android-like status bar at the top where it appears in the reference.
- Respect the top safe area and bottom gesture/navigation area.
- Use a consistent app content width and internal horizontal margins.
- Long screens should scroll vertically; do not shrink all content until it becomes unreadable.
- The bottom navigation should remain anchored at the bottom on the main app sections where it appears in the references.
- On onboarding, PIN, and other focused flows, follow the reference image rather than forcing the main bottom navigation onto the screen.

### Responsive behavior

The primary fidelity target is the Pixel-style portrait phone. If the prototype is opened on a wider browser:
- Keep the app as a centered phone-sized or mobile-width experience.
- Do not stretch the phone UI to fill a desktop canvas.
- Do not redesign it as a desktop dashboard.
- Keep all controls usable at smaller mobile widths.
- Avoid horizontal scrolling.
- Let long settings and analytics pages scroll vertically.

---

## 4. Shared application shell and navigation

### Shared brand header

Where shown, reproduce the BloomCycle header:
- BloomCycle floral mark / flower symbol.
- BloomCycle wordmark.
- “MENSTRUAL WELLNESS” subtitle where visible.
- Back arrow or menu icon where shown.
- Notification bell where shown.
- Cherry blossom decoration where shown.

Do not force the exact same header arrangement onto every screen. Follow each screen reference.

### Main bottom navigation

The main app references show five destinations:

1. **Home**
2. **Calendar**
3. **Insights**
4. **History**
5. **Settings**

Requirements:
- Use these labels exactly.
- Use the corresponding simple line icons shown in the references.
- Clearly highlight the active destination using the soft pink selected background / stronger pink icon treatment.
- Clicking a tab must navigate to its matching screen.
- The selected tab must update to match the current destination.
- Do not add extra tabs.
- Do not rename tabs.
- Do not remove the tab bar from main app pages where it is shown.

### Navigation consistency

- Back arrows return to the previous logical screen.
- The onboarding sequence advances in the order represented by the references.
- “Skip” actions only skip the optional step shown; do not skip unrelated onboarding steps.
- The PIN lock gate is a separate entry screen shown when PIN protection is enabled in the represented flow.
- Do not make decorative flowers or non-control cards clickable unless the reference clearly indicates an action.

---

## 5. Reference screen inventory and screen-by-screen requirements

Use the uploaded numbered files to map each reference to the corresponding screen below. The screen descriptions are an index to help identify the images; the images themselves remain the visual authority for exact positioning, wording, and detail.

### Screen 01 — Splash / Welcome

**Purpose:** Introduce BloomCycle.

Recreate the welcome screen shown in the first reference:
- BloomCycle branding and floral mark.
- Main botanical / feminine illustration.
- “Your Private Cycle Companion” headline.
- The supporting phrases visible in the reference, including “Track • Understand • Discover” and “All on your device”.
- Primary **Get Started** action.
- Soft pink background and decorative sakura elements.

Interaction:
- **Get Started** opens the first onboarding step.
- Do not add sign-in, account creation, subscription, or social login.

### Screen 02 — Privacy Pledge

**Purpose:** Explain the privacy-first positioning shown in the reference.

Preserve the main heading:
- **Your data stays on your device**

Preserve the visible supporting message and the three benefit rows shown in the reference:
- **100% Offline**
- **Your Records are Private**
- **You Control Your Data**

The screen includes a **Skip** action, progress indicator, and **Next** action.

Interaction:
- **Next** advances to the next onboarding screen.
- **Skip** follows the skip behavior represented by the onboarding flow.
- Keep the shield / lock illustration and floral decoration.

Important:
- The reference explicitly presents offline use, no accounts, no cloud, and no tracking. Do not add cloud sign-in or account setup to this flow.

### Screen 03 — Create Profile / Profile Setup

**Purpose:** Collect the profile details shown in the onboarding reference.

Visible content includes:
- **Let’s set up your profile**
- Supporting personalization text.
- **Your Name**
- **Date of Birth**
- Automatically displayed **Age** value.
- **Relationship Status (Optional)**
- Back control, progress indicator, and **Next** button.

Interaction:
- Name field can be edited.
- Date of birth can be selected.
- Age display updates from the entered date of birth if implementing a working demo.
- Relationship status remains optional.
- **Next** advances to past cycle history.

Important:
- Use the example values visible in the uploaded image only as sample data.
- Do not treat example profile information in the mockup as a real user account.
- Do not add extra profile fields to this onboarding screen.

### Screen 04 — Add Past Cycle History

**Purpose:** Allow optional entry of prior period date ranges.

Preserve:
- **Add past cycle history?**
- **Optional**
- Supporting text about adding 1–6 recent periods.
- Date-range cards.
- Individual remove icons.
- **Add another period**
- Note that this can be skipped and added later in Settings.
- **Skip** and **Next** actions.
- Progress indicator and floral accents.

Interaction:
- Date-range entries can be added and removed.
- Keep the maximum of six recent periods as shown.
- **Skip** continues without requiring historical entries.
- **Next** continues to the PIN setup step.
- Do not invent a different history-import workflow.

### Screen 05 — Set a Privacy PIN

**Purpose:** Offer optional local PIN protection during onboarding.

Preserve:
- **Set a Privacy PIN**
- **Optional**
- The visible explanation for creating a 4–6 digit PIN.
- PIN entry dots.
- Numeric keypad.
- Delete/backspace control.
- **Skip**
- **Set PIN**
- Supporting note about enabling or changing the PIN later in Settings.
- Onboarding progress indicator.

Interaction:
- Numeric keys enter digits.
- Delete removes the most recent digit.
- Enforce the displayed 4–6 digit requirement for the prototype.
- **Set PIN** proceeds only when a valid-length PIN has been entered.
- **Skip** continues without enabling PIN protection.
- Do not display the actual PIN in plain text.

### Screen 06 — PIN Lock Gate

**Purpose:** Represent the app lock screen when PIN protection is enabled.

Preserve:
- BloomCycle branding.
- Lock illustration.
- **Enter your PIN**
- **Unlock BloomCycle to continue**
- PIN dots.
- Numeric keypad.
- Fingerprint affordance shown in the reference.
- Delete control.
- **Forgot PIN?**

Interaction:
- PIN keypad accepts entry.
- For the prototype, use a clearly defined demo PIN or a simulated unlock state; do not pretend a real security system exists.
- The fingerprint control may show a prototype-only simulated state.
- **Forgot PIN?** must not claim cloud recovery, because the privacy pledge says there is no cloud.
- Do not invent a recovery service or a server-side account.
- If the recovery action cannot be represented from the references, keep the action visually faithful and make its prototype behavior a simple explanatory state rather than inventing a new recovery workflow.

### Screen 07 — Today Dashboard / Home

**Purpose:** Main everyday landing screen.

Recreate the dashboard composition:
- BloomCycle header, menu, and notification bell as shown.
- Main cycle-day hero card.
- Current phase badge.
- Estimated next period and countdown.
- Quick actions, including **Log Today**, **Period**, **Mood**, **Energy**, and **More**, as shown.
- Summary cards for cycle and wellness metrics visible in the reference.
- **Your Insight Today** card.
- **Cycle Anomaly Notice** card.
- Main five-item bottom navigation with **Home** active.

Interaction:
- **Log Today** opens the Daily Log.
- Quick actions open the corresponding logging interface or relevant quick-log state.
- Calendar-related cycle information can navigate to Calendar.
- Insight and anomaly cards can open the relevant Insights view if represented by the prototype navigation.
- Use only the metrics and content shown in the reference. Treat them as illustrative sample data.

Important:
- Predictions must be labelled as estimated where the reference labels them as estimated.
- Do not present example predictions as medically certain.

### Screen 08 — Cycle Calendar

**Purpose:** Show the monthly cycle calendar.

Preserve:
- **Cycle Calendar**
- Subtitle about tracking periods, fertile window, and ovulation.
- Month title and previous/next month controls.
- Seven-column calendar layout.
- Day labels and date positions.
- Pink period-day markings.
- Soft green fertile-window marking.
- Ovulation marker.
- Today indicator.
- Legend for **Period**, **Fertile Window**, **Ovulation**, and **Today**.
- **Cycle Summary** card.
- Cycle length, period length, and next period information.
- **This Cycle** progress card.
- Main bottom navigation with **Calendar** active.

Interaction:
- Month arrows change the displayed month.
- Date cells can be selected.
- Selection should provide a simple visual selected state and show the date's represented information where possible.
- Do not add extra calendar modes or event types not shown in the references.

### Screen 09 — Daily Log / Quick Log

**Purpose:** Fast daily check-in.

Use the uploaded Daily Log reference image or images for exact layout. Preserve the visible components, including:
- BloomCycle header and date.
- **Daily Log** heading and supporting text.
- **Period Status** options, including the labels visible in the reference.
- **Symptoms** section with selectable symptom tiles.
- **Mood Today** selector.
- Sleep field / duration control.
- Optional notes field.
- **Save Log** primary action.
- **Skip for Today** where visible.
- Floral decoration and bottom navigation only where the specific reference shows it.

Interaction:
- Period status selection is single-select.
- Symptoms are multi-select.
- Mood is single-select.
- Sleep value can be adjusted if the reference provides the controls.
- Notes can be typed.
- **Save Log** stores the demo entry locally in prototype state and shows a confirmation state.
- **Skip for Today** returns to the relevant main screen without saving a log.
- Keep the quick-log screen quick; do not overload it with every advanced field from the More Details page.

### Screen 10 — Daily Log / More Details

**Purpose:** Expanded wellness entry.

Preserve the exact structure and content from its reference:
- **Daily Log – More Details**
- Date selector / date pill.
- Cycle day and phase summary.
- **Flow Intensity** options.
- **Energy Level** control.
- **Stress Level** control.
- **Cramps (Pain Level)** scale.
- **Sleep** duration and adjustment controls.
- **Physical Activity** options.
- **Other Wellness** symptom tiles.
- **Notes (Optional)** field and character count if visible.
- **Save Log** button.

Interaction:
- Flow intensity is single-select.
- Energy and stress values can be changed.
- Cramp level can be selected from the displayed scale.
- Sleep duration can be adjusted.
- Physical activity is selected from the visible options.
- Other wellness symptoms can be multi-selected.
- Notes can be edited.
- Save the demo data locally and show a confirmation state.

Do not add additional health measurements or medical assessment features.

### Screen 11 — Insights & Analytics

**Purpose:** Visualize cycle and logged-data patterns.

Preserve the visible sections:
- **Insights & Analytics** title and subtitle.
- Time range selectors: **This Cycle**, **3 Cycles**, **6 Cycles**, **12 Cycles**.
- Summary metric cards:
  - Cycle Length
  - Period Length
  - Last Cycle
  - Next Period
- **Cycle Trend** chart.
- **Symptom Patterns** section.
- **Mood Analysis** chart.
- **Phase-wise Insights** cards.
- **Your Key Insight** card.
- Main bottom navigation with **Insights** active.

Interaction:
- Time-range controls change the selected state and update the displayed sample view if practical.
- Charts should be actual prototype charts or carefully recreated chart components, not a screenshot pasted into a card.
- Keep the same axes, labels, values, and chart appearance as the reference.
- Do not invent additional analytics categories.
- All chart values are demonstration data, not actual user data.

### Screen 12 — Cycle History

**Purpose:** Browse previous cycles and compare historical patterns.

Preserve:
- **Cycle History** title and subtitle.
- Filter controls: **All Cycles**, **Last 6**, **Last 12**, **Custom**.
- Summary cards for total cycles, average cycle length, average period length, and cycle regularity.
- **Cycle Records** list.
- Newest-first sort control where shown.
- Individual cycle date ranges and length summaries.
- Current marker where shown.
- **Cycle Comparison** chart.
- **Common Symptoms** section.
- **History Insight** card.
- Main bottom navigation with **History** active.

Interaction:
- Filters update the visible list and selected state.
- Selecting a cycle record opens Cycle Details.
- Sorting control can switch the displayed order if represented by the reference.
- Custom filter should only expose controls supported by the image; do not invent a complex filtering system.

### Screen 13 — Individual Cycle Details

**Purpose:** Inspect a single historical cycle.

There may be two reference images for this screen. Use both if both are supplied, preserving the screen layout and details each one demonstrates. Do not combine them into a new layout that neither reference shows.

The reference content includes:
- **Cycle Details**
- Cycle date range and cycle index.
- Cycle length.
- Period length.
- Cycle pattern / regularity.
- Next period information where shown.
- **Cycle Timeline** with phase color coding.
- Phase legend, including the visible phase names.
- **Daily Overview** or **Daily Logs** section.
- Tabs for the categories visible in the reference, such as Summary, Symptoms, Mood, Flow, and Notes.
- Daily log rows or day-by-day entries.
- **Cycle Highlights** or **Top Symptoms** sections where shown.
- Mood trend chart where shown.
- **Key Insights** / **Cycle Insight** card.
- Main bottom navigation with **History** active.

Interaction:
- Previous/next cycle controls work if shown.
- Tabs change the visible content panel.
- Daily rows open their represented detail state if the reference indicates this.
- **View in Calendar** works if shown.
- Preserve the exact tab names and order from the corresponding image.

### Screen 14 — Settings & Preferences

**Purpose:** Central settings hub.

Preserve the reference's sections and labels:
- **Settings & Preferences**
- **My Profile**
- **App & Tracking**
  - **Reminders & Notifications**
  - **Cycle & Tracking Preferences**
  - **Health & Wellness Goals**
- **Privacy & Security**
  - **App Lock (PIN / Biometrics)**
  - **Hide Sensitive Information**
  - **Change PIN**
- **Data & Backup**
  - **Backup & Sync**
  - **Export Data**
  - **Delete Data**
- **App Preferences**
  - **Appearance**
  - **Language**
  - **Units**
- **About**
  - **About BloomCycle**
  - **Rate & Review**
  - **Help & Support**
- Main bottom navigation with **Settings** active.

Interaction:
- Each visible row should respond to a tap.
- Where a corresponding reference screen exists (profile and reminders), navigate to it.
- Toggles change their visual state.
- Appearance selector changes the selected state; do not invent a new theme beyond what the reference shows.
- Export and delete actions should show appropriate prototype confirmation / demonstration states only.
- Do not claim that a real file export, deletion, cloud backup, or device-level security action has occurred unless implemented.

**Important reference conflict:** The Privacy Pledge says the app is offline, has no cloud, and has no tracking. The Settings reference also displays a **Backup & Sync** row with an ON state and describes secure account backup. These statements conflict. Do not invent a cloud architecture or claim cloud sync works. Preserve the visible settings row for visual fidelity, but do not implement real cloud synchronization in this prototype. Flag this conflict for product-owner resolution before production.

### Screen 15 — My Profile

**Purpose:** Display personal and cycle information.

There may be two profile reference images. Use both as alternate visual references for the same screen concept. Do not silently discard either. Preserve the visible content and layout of the chosen/associated reference image.

The references show:
- **My Profile**
- Profile identity block / avatar or profile illustration.
- Personal details such as date of birth, height, weight, and other displayed fields.
- **Personal Information** or **Personal Details** section.
- **Cycle Information** section.
- Average cycle length.
- Average period length.
- Cycle regularity.
- Last period and next period information where shown.
- **Health Goals** section.
- **Quick Stats** where shown.
- **Fun Fact** where shown.
- **Edit Profile** action where shown.
- Main bottom navigation with **Settings** active.

Interaction:
- Edit controls open editable fields for the corresponding visible information.
- Save updates the local prototype state.
- Keep fields and labels tied to the selected reference; do not combine every possible field from both images into a newly invented profile.
- Treat all personal and health-related sample values as illustrative.
- Do not infer a real identity from the sample profile image or sample data.

### Screen 16 — Reminders & Notifications

**Purpose:** Configure the reminders represented in the reference.

Preserve:
- **Reminders & Notifications**
- Supporting subtitle.
- **Master Notifications** toggle.
- **Cycle Reminders**
  - **Period Reminder**
  - **Ovulation Reminder**
  - **Fertile Window Reminder**
  - **Cycle End Reminder**
- **Daily & Wellness Reminders**
  - **Daily Log Reminder**
  - **Medication Reminder**
  - **Hydration Reminder**
  - **Self-Care Reminder**
- **Notification Preferences**
  - **Notification Sound**
  - **Vibration**
  - **Show on Lock Screen**
  - **Hide Sensitive Content**
- The explanatory note about reminders being based on cycle data.
- Main bottom navigation with **Settings** active.

Interaction:
- Toggles switch on and off.
- Timing dropdowns open and allow selection from the options actually shown or clearly supported by the reference.
- Master Notifications controls the subordinate reminder toggles.
- Do not send actual device notifications in the prototype.
- Do not add new reminder categories.

---

## 6. Reusable components

Create reusable components to keep the implementation consistent. Reuse is for visual consistency only; do not force a component into a screen where it is not present in the reference.

### Brand components
- BloomCycle logo / wordmark group.
- Flower mark.
- Optional “MENSTRUAL WELLNESS” subtitle.
- Header back control.
- Header menu control.
- Notification bell.

### Navigation components
- Main five-item bottom navigation.
- Onboarding progress indicator.
- Back / next navigation controls.

### Surface components
- Rounded card.
- Soft section container.
- Small metric card.
- Highlight / insight card.
- Date-range card.
- List row with icon and chevron.

### Input components
- Rounded text field.
- Date field / date picker.
- Select / dropdown row.
- Pill button.
- Primary gradient button.
- Secondary outlined button.
- Toggle switch.
- Numeric PIN keypad.
- PIN dot indicator.
- Multi-select symptom tile.
- Single-select option tile.
- Segmented control.
- Slider / scale where shown.
- Notes text area.

### Data display components
- Cycle phase badge.
- Cycle timeline.
- Calendar day cell.
- Calendar legend.
- Summary metric.
- Progress bar.
- Bar chart.
- Line chart.
- Donut chart.
- Symptom frequency bar.
- Daily history row.

### Component behavior
- Selected states must be visually clear.
- Controls should have pressed / selected feedback.
- Use consistent corner radii, spacing, icon weight, and text sizes.
- Avoid inconsistent button heights and mismatched card padding.

---

## 7. Prototype interaction requirements

This is a **prototype**, not a production health application. It should nevertheless behave coherently when clicked.

### Navigation
- Every main bottom navigation item opens the matching screen.
- Back controls return to the previous logical screen.
- Onboarding Next / Skip controls follow the screen sequence.
- Dashboard quick actions open the corresponding logging flow.
- History records open Cycle Details.
- Settings rows open the corresponding screen when one is included in the reference set.

### Form behavior
- Text fields accept input.
- Date controls allow date selection.
- Selectors visibly update.
- Toggle controls switch state.
- Multi-select tiles support more than one selected symptom.
- Single-select controls allow only one selected option.
- Notes fields accept text.
- Save actions update local prototype state and show a visible confirmation.

### Local demo state
- Use local in-prototype state or local demo data only.
- Do not connect to a backend.
- Do not create user accounts.
- Do not send data to cloud services.
- Do not add analytics tracking.
- Do not claim data persists securely across devices.
- If data persistence is unavailable in the prototype environment, clearly treat the state as a demo session.

### Sample data
- Use only the values visible in the reference images.
- Do not invent a new realistic health profile.
- Where different reference images show different example values, keep each screen faithful to its own reference rather than silently harmonizing values.
- Make clear within the prototype that data is sample/demo data if a disclosure is needed.

### Confirmation and error states
- A save action may show a small success message or confirmation state.
- Invalid required input may show a simple validation message.
- Avoid adding elaborate dialogs or flows that are not supported by the references.
- Destructive actions such as Delete Data must not execute silently.

---

## 8. Charts, cycle information, and health-related language

The prototype must reproduce the chart and cycle-data presentation shown in the reference images, but it must not imply medical certainty.

- Preserve the labels and values visible in each relevant reference.
- Keep predicted dates explicitly identified as estimates where the reference does so.
- Use “estimated” / “likely” language only where it is visible in the reference.
- Do not add diagnosis, fertility guarantees, pregnancy predictions, treatment recommendations, or medical advice.
- Do not claim the app can diagnose irregularities or health conditions.
- Do not change the meaning of the phase labels.
- Keep the phase colors consistent with the reference images.
- Treat all chart and metric values as illustrative sample data.

---

## 9. Accessibility and usability

These are implementation quality requirements and must not change the reference design.

- Keep text legible against pale pink backgrounds.
- Ensure sufficient contrast for primary text and controls.
- Do not use color as the only indicator for period, fertile window, ovulation, or selected states; preserve the labels, symbols, and legend.
- Make touch targets comfortable on a phone.
- Ensure the selected tab and selected option are distinguishable.
- Keep field labels visible when users enter values.
- Ensure all screens can scroll where content exceeds the viewport.
- Avoid clipping the bottom action or bottom navigation.
- Support Android back behavior in the prototype where possible.

---

## 10. What must not be added

Do not add any of the following unless they are explicitly present in the supplied reference images:

- Login or sign-up.
- Email or phone verification.
- Social login.
- Subscription plans or payment screens.
- Advertisements.
- Community, chat, or social feed.
- Doctor booking or telehealth.
- E-commerce.
- Pregnancy mode.
- Fertility guarantee or conception tools.
- AI chatbot.
- Medical diagnosis.
- Cloud account or multi-device sync.
- External integrations.
- Extra navigation tabs.
- Extra dashboard widgets.
- New charts or metrics.
- New profile fields.
- New reminder types.
- New settings categories.
- A desktop dashboard.
- A different brand identity or color palette.

---

## 11. Build order

Build the prototype in the following order so that the visual system is established before the full flow is connected:

1. Establish the Soft Sakura Pink design tokens from the reference images.
2. Build shared typography, buttons, cards, icons, and navigation.
3. Build the onboarding screens in sequence.
4. Build the PIN setup and PIN lock screens.
5. Build the main Home dashboard and bottom navigation.
6. Build Calendar.
7. Build Daily Log and More Details.
8. Build Insights & Analytics.
9. Build Cycle History and Individual Cycle Details.
10. Build Settings & Preferences.
11. Build My Profile.
12. Build Reminders & Notifications.
13. Connect all visible navigation and interactions.
14. Compare every completed screen against its corresponding reference image.
15. Correct mismatched spacing, colors, typography, card proportions, and labels.

Do not start by creating a generic dashboard and then forcing the remaining pages to match it. Use the supplied screen references to establish the actual layout of each page.

---

## 12. Visual quality assurance checklist

Before considering the prototype complete, compare each screen directly with its supplied reference image.

### Global checks
- [ ] BloomCycle branding is consistent.
- [ ] Soft Sakura Pink palette matches the references.
- [ ] Serif and sans-serif hierarchy is preserved.
- [ ] Card shapes and spacing are consistent.
- [ ] Floral decoration is restrained and placed similarly.
- [ ] Pixel-style portrait layout is maintained.
- [ ] No unrelated design system has been introduced.

### Screen checks
- [ ] Splash screen matches Screen 01.
- [ ] Privacy Pledge matches Screen 02.
- [ ] Profile Setup matches Screen 03.
- [ ] Past Cycle History matches Screen 04.
- [ ] Set a Privacy PIN matches Screen 05.
- [ ] PIN Lock Gate matches Screen 06.
- [ ] Today Dashboard matches Screen 07.
- [ ] Cycle Calendar matches Screen 08.
- [ ] Daily Log matches Screen 09.
- [ ] Daily Log – More Details matches Screen 10.
- [ ] Insights & Analytics matches Screen 11.
- [ ] Cycle History matches Screen 12.
- [ ] Individual Cycle Details matches Screen 13.
- [ ] Settings & Preferences matches Screen 14.
- [ ] My Profile matches Screen 15.
- [ ] Reminders & Notifications matches Screen 16.

### Interaction checks
- [ ] All five bottom navigation destinations work.
- [ ] Onboarding sequence works.
- [ ] Skip actions work where shown.
- [ ] PIN entry and delete controls respond.
- [ ] Calendar month navigation responds.
- [ ] Daily Log selections respond.
- [ ] Save Log produces a visible prototype confirmation.
- [ ] Insights range controls respond.
- [ ] History filters respond.
- [ ] Cycle record opens Cycle Details.
- [ ] Settings rows and toggles respond.
- [ ] Profile editing responds.
- [ ] Reminder controls respond.
- [ ] No control appears interactive if it has no action.

---

## 13. Final delivery expectation

Deliver a cohesive, navigable BloomCycle Android prototype that closely reproduces the supplied numbered reference images.

The final result must:
- Look like the same app across every page.
- Preserve each reference screen's structure and hierarchy.
- Preserve visible labels and content.
- Include working prototype navigation and interactions.
- Use local sample/demo state only.
- Avoid invented features and unsupported claims.
- Be easy to review screen by screen against the original images.

**Final instruction:** When in doubt, follow the uploaded reference image. Do not “improve” a screen by changing its structure. Do not shorten or simplify the design. Do not fill gaps with assumptions. Recreate what is shown, and keep everything else out.
