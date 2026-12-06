# VitaCore Klinik 5.18 – Swing panel and usability improvements

## Functional changes
- Poliklinik → Bu Bölümün Hekimleri now filters the doctor list to the selected department. The selected department persists through responsive redraws; Turkish characters and longer/truncated department names are normalized.
- Health calendar is a month-grid Swing view with previous/next month controls, selectable dates, event markers and a selected-day detail panel.
- Help menu includes FAQ; FAQ page has expanded accordion answers.
- Health Library topics open their own detailed Swing dialog, with an image, topic-specific information and a link to the related module.
- Review cards now include doctor name and specialty.
- Chief physician page is reachable from the home dashboard.
- Login accepts both `bashekim` and `başhekim`; the first-install credential is shown in the sign-in panel. Registration form is scrollable and validation failures are shown in a dialog.
- Medication, dermocosmetic and supplement catalogues have more entries and richer descriptions, unique visuals and safety notes.
- Main dashboard appointment list shows up to 18 active appointments; allergy and medication safety notices are expanded.
- Dark-mode menu bar and popup menu styling is explicitly themed.
- Logo/image rendering uses direct high-quality bicubic resampling.

## Swing implementation
- Main screens remain Java Swing `JFrame`, `JPanel`, `JDialog`, `JTable`, `JTabbedPane`, `JComboBox`, `JRadioButton`, `ButtonGroup`, `JCheckBox`, `JScrollPane`, `GridLayout`, `BorderLayout` and `CardLayout` components.
- No HTML web page is used as the application shell. HTML is only used in a few Swing label strings for compact typography.

## Validation
- Java 17 source compile: passed.
- SelfTest: 37/37 passed.
- PreviewNavigationTest: 28/28 modules and department filter checks passed.
- Feature previews: 6 Swing screens captured.
- MySQL login/registration requires the user's local XAMPP database to be imported and running.
