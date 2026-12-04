# Theme palette study

Design candidate for the UI/UX interview; not implemented. Base colours are approximate central-swath samples of the owner's light/dark reference photographs, not standardized pigment values. Original photos remain chat attachments; this document records the derived candidate colours only.

![Palette study](images/ux-theme-palette.svg)

| Theme / candidate role | Background | Text | Calculated text contrast |
|---|---|---|---|
| Light pale-blue surface | #8ABDD8 | #121212 | 9.23:1 |
| Light strong-blue action | #094ECB | #F7F7F7 | 6.61:1 |
| Dark orange action | #B64A0D | #F7F7F7 | 4.93:1 |
| Dark slate surface | #2C2A31 | #F7F7F7 | 13.22:1 |
| Light No RPE recorded label | #66666C | #F7F7F7 | 5.32:1 |
| Dark No RPE recorded label | #B9B7C0 | #121212 | 9.45:1 |

These flat colour pairs exceed the 4.5:1 normal-text minimum described by [W3C WCAG contrast guidance](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html). Calculations use sRGB relative luminance. This is not a full app accessibility assessment: actual component states, chart markers, focus, font scaling and screen-reader behavior still need verification. [Android accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps) also calls for sufficient text contrast, usable touch targets and meaningful control descriptions.

The No RPE recorded label is a distinct neutral state, not an effort of zero. It needs visible text and an accessible marker description in addition to colour. Palette roles above are proposals for the later wireframes; the owner selected the colour families and delegated contrasting text selection.

## Implemented component pairs

The app uses pale blue/ink for light containers and strong blue/paper for primary actions. Dark primary actions use pale orange `#FFB68C` with `#3B1300` (9.63:1), with raw sienna/paper retained for the goal container (4.93:1). Slate/paper is the dark surface pair. System appearance is the default, with Light/Dark overrides in Settings.

Calculated normal-text foreground/background pairs in `CoachTheme.kt` range from **4.93:1 to 17.70:1**. All ten blue-to-orange RPE label stops exceed 4.5:1 against paper; missing-effort labels use the neutral pairs above. Surface-container roles are also explicitly paired with the theme's on-surface colour. Disabled controls use Material's disabled treatment and are not represented as normal-text contrast passes. Android verification includes focus/selected states, slider semantics and a 360dp-wide layout at 1.6× font scale; the chart also provides a selectable text list for overlapping points and screen readers.
