# Changelog

## [0.30.1]

- The long-press loyalty shortcuts no longer bring up the fingerprint prompt.
- A "Loyalty Cards" tile for the pull-down Quick Settings panel opens straight to the loyalty
  cards, without the fingerprint lock. Add it from the panel's edit (pencil) button.

## [0.30.0]

- Fingerprint lock (More › This phone › Fingerprint lock, off until turned on). Ledger locks when
  it opens and after 5 minutes away; the phone's own PIN or pattern unlocks it when a fingerprint
  doesn't work, so there's no separate PIN. Loyalty cards (and the long-press shortcuts) open
  without unlocking. With the lock on, the recent-apps view shows a blank screen (Android 13+);
  screenshots still work.

## [0.29.0]

- More › Cash Flow (needs server 0.130): checking after what's set aside, the lowest point before
  payday, and everything coming out and in, grouped by paycheck (three pay periods). Only the
  period you're in is open, first 4 items, "+ N more" for the rest. Card and 0% payments are red;
  tap one to change it (Full / None / Set), with what it does to the lowest point. Set saves it for
  the web and the Tracker too. Bonuses waiting to arrive show in gray, not counted.
- More › Set Aside: what's left of each set-aside and what's been spent from it, Done to release
  the rest, and setting money aside by hand.

## [0.28.3]

- Card payments no longer say "after bills".

## [0.28.2]

- Owed to You lists a person's open charges newest first.

## [0.28.1]

- **Owed to You hides what's paid:** people who owe nothing are hidden behind "Show paid up", and a
  person's paid charges and payments back behind "Show paid".

## [0.28.0]

Needs server 0.118.0.

- **Mark paid** on Owed to You: tick charges and mark them paid without linking a payment (cash, or
  settled another way), with an optional note. They show under Paid as "Marked paid", with Undo.

## [0.27.1]

- **Card images keep see-through backgrounds.** A PNG logo is no longer turned into a JPEG (which
  made its clear background black); it sits whole on the card's color. Pictures still fill the card.
  White is a new card color, with dark text on light colors. Re-pick an image that came out black.

## [0.27.0]

Needs server 0.117.0.

- **Loyalty cards** on the Cards tab (Credit | Loyalty at the top): the household's store cards as
  tiles, most used first, with search once there are more than four. Tap one to show it: the screen
  goes to full brightness and stays on until you leave, the barcode fills the width with the number
  under it, and "Number only" shows just the number, large.
- **Adding a card:** the camera opens to scan its barcode (number and type are read on the phone),
  or type the number and pick the type. Then the store, member, a color, and an image from the
  phone's photos (shrunk before it's sent).
- **Long-press the app icon** for Loyalty Cards and the three cards used most.
- Cards and their images are kept on the phone, so they show at the register with no signal.
- The QR scanner on the first screen now also reads card barcodes, held either way.

## [0.26.0]

Needs server 0.116.0.

- **Transactions:** tapping one opens a full page instead of a sheet: the category in a dropdown,
  "This charge" or "All from …", Save category, a Not spending (transfer) switch, and Someone owes me
  (who, how much, Half, All) or, for money in, Paid back by.
- **Owed to You** in More: who owes what, and for each person their open charges (tick any),
  payments that add up to some of them (Link, Not this), and what's been paid back (Unlink).
- **Review:** Paid back? lists Zelle, Venmo, PayPal and transfer money in that adds up exactly to
  someone's charges, to approve.

## [0.25.0]

Needs server 0.115.0.

- **Transactions:** "Someone owes me" in a charge's sheet: pick the person (or add one) and how much,
  with Half and All. The charge shows "Owed · name $amount". Money in can be put under "Paid back
  by" that person. Their share leaves your spending, as on the web's Owed to You.

## [0.24.1]

### Fixed
- **Updates:** "Couldn't check for updates (HTTP 403)" on Wi-Fi. The check used GitHub's API, which
  allows 60 checks an hour per internet address, shared by everything on the home network. It now
  reads the latest release through github.com's download links instead, and only falls back to the
  API.

## [0.24.0]

Needs server 0.114.1.

- **Cards:** the stack stays, with Card Details under it as on the web: what to pay this cycle ("in
  full, no interest", "clears it by…", "nothing due"), then balance, statement with its due date,
  and new since the statement. The per-card spending bars are only in Insights › Budget now.
- **Tracker:** each section has the web's paid and pending line with a bar. Follows Pay Settings:
  one section per paycheck, or the whole month, when set that way.
- **More:** one App Version row, with an Update button when there's a new version (blue, not
  teal). The amber dot only shows for review items that came in since Review was last opened.

## [0.23.0]

Needs server 0.114.1.

- **Month:** card payments are in one Cards group, as on the web, with paid of planned and a bar.
  A paid card shows its date, what was planned, any amount over, and "balance transfer", "after
  bills" or "auto". They're no longer listed under each half or "Paid from what's left over".
- **Transactions:** Amazon charges no longer say "guessed". A charge split by item shows its
  category (or how many) and opens to its items, view only.
- **More:** an update and items to review both show: the update dot on top, the review dot peeking
  out under it.

## [0.22.2]

Needs server 0.109.0.

- **Insights › Overview:** the ring has the income ring around it, as on the web: dark for income
  received so far, on a pale track. "Income" in the list has its dark dot.
- **Card file:** a notification ("Card file due", off until turned on) and a Today item each month
  when the card file for cards used by others is due.

## [0.22.1]

Needs server 0.106.5.

- **Cards:** a 0% card also shows the payment that clears it by the offer's end ("$1,867/mo clears
  it by Feb 2028"), beside its planned payment.

## [0.22.0]

Needs server 0.106.3 for the card amounts below.

- **Cards:** each card's amount is what's planned for it: a payment set on the web's Payments
  page first; on a 0% card, the month's debt payment rather than the pace that clears it by the
  offer's end; otherwise what's left on the statement. "To cards" on Today and card reminders use
  the same amounts.
- **Notifications:** a new one, "Amazon sync stopped", for the Amazon extension (off until turned
  on).
- **Setup** says Ledger throughout, and updates come from `thorin29/ledger-app`.

## [0.21.0]

Needs server 0.101 (with an older server, Today and Insights stay as they were).

- **The app is called Ledger.**
- **Today** leads with what's available to spend on the main card's statement (until it closes,
  with about how much a day), then checking and the month's budget left, the statement so far,
  **Needs You** (a bill pending at the bank, items to review, a budget past its limit, checking
  running short) and the next bills, each with Record.
- **Tracker** (was Month): a bill whose payment is already at the bank says "Pending at the bank";
  a bill shows overdue only two days past its due day ("Due yesterday", "Due 2 days ago" before that).
- **Cards** opens with the main card's statement: charged so far, bills still to land, the budget
  left on it and the projected statement.
- **Insights** is Overview (income vs expenses, the outlook in the worst and best case, last
  month, debt) and Budget (the month, each card's statement, and by card), as on the web.
- **More** has Review, Transactions (search, "Needs a category", pending, money in, and a sheet to
  set a category or mark a transfer) and Notifications.
- **Notifications:** 14 kinds, all off until turned on under More → Notifications, plus quiet
  hours (9 PM – 7 AM). One job checks the server about every 30 minutes while any is on. The older
  bill, card, weekly and plan reminders are replaced by these.

## [0.20.0]

Needs server 0.46.

- **Pull down to refresh** on Today, This month, Cards, Insights and Plan: reloads from the server
  and sends anything waiting (it doesn't ask the bank; the bank button on Today does that).
- Where this month's money goes is a donut of money in, with a red outer ring when spending passes it.

## [0.19.0]

Needs server 0.45.

- Charts on Insights, as on the web: where this month's money goes, whether spending is on pace,
  the 0% balance against the end of the offer, and money in against money out by month.

## [0.18.0]

Needs server 0.44.

- **Will checking cover it?** on Insights: whether checking covers every bill and full card payment
  through next month, the lowest point, and what each paycheck has to pay.
- An alert when checking would run short on a coming due date, once per date.
- **Make it a bill** on a charge in the plan's transactions.

## [0.17.0]

Needs server 0.43.

- The spending plan is monthly. The headline on Today and Insights is **safe to spend** on extras this
  month, after every bill and the essentials still to come, or "Over by".
- **How it adds up:** money in, bills (paid, due, overdue), the debt payment, the pool, spent, left
  and essentials still to come. Tap a line to see what's in it.
- Each budget opens to its categories, and each category to its transactions. Extras show their
  room, which is never more than safe to spend.
- **Can we afford it?** with one or more purchases, worked out on the phone.
- Earlier months on Insights show their plan.
- One running-low alert, on the month's total: when safe to spend drops under $200, and again if it
  goes over. The payday alert is gone until cash timing returns.

## [0.16.0]

Needs server 0.42.

- "Envelopes" are now the spending plan, and each line is a budget.
- The headline on Today and Insights is a donut of what's left by kind (essentials, planned,
  flexible, and any overage), with what each covers.
- Payday plan on Insights: the debt payment, bills to hold, what to send each card and whether it
  pays it to zero, and what stays in checking.
- Money in against money out for each recent pay period.
- Notifications: the payday plan on payday morning, and once per pay period when the money left runs
  out.

## [0.15.0]

Needs server 0.41.

- The headline is now everything left across all envelopes (or how far over), with the flexible part
  under it, so it matches the envelopes below.
- "Can I afford it?" is replaced by a summary: what's left and over in essentials, planned and
  flexible, and in total.
- Insights can show the envelopes for this pay period or this month.
- Bills come from what's due before the next payday; Amazon charges count by what was in each order.

## [0.14.0]

Needs server 0.40.

- Spending envelopes. Today shows the flexible money left until payday, and a sentence when an
  envelope is used up. Insights leads with where each paycheck goes, every envelope (tap one for
  its categories), and "Can I afford it?", which shows what a purchase would take from the other
  envelopes. Limits and the envelopes themselves are set on the web.

## [0.13.1]

Needs server 0.39.2.

- Today's balance shows when the bank itself last updated it ("Bank data as of 4:12 AM") and when
  the server last checked.

## [0.13.0]

Needs server 0.39.

- Today: when the bills balance comes from the bank, it shows when the bank was last read and a
  button to read it again, in place of tap to edit.
- Review: repeating charges can be added as bills or dismissed here, not only on the web. Short
  notes explain "Done for you" and what recording a match does.

## [0.12.0]

- "Paying off" on Insights: bills paying off a balance, with what's left and when each ends.
  Needs server 0.37.

## [0.11.0]

Needs server 0.35 for the invite QR.

- Second person setup from a QR code: on the first screen, Scan QR code and scan the invite from
  the web (Settings → Sign-in & people). The app checks the server, asks for a username and
  password of their own, creates the account and signs the phone in. A `budget://join` link
  opens the same way.

## [0.10.0]

Needs server 0.34.

- The budget plan at the top of Insights: where the income goes (one bar, with the shortfall past
  its end), the card budget with each card's bills and spending since its statement closed and
  the spending room left, and category targets.
- The Cards tab shows each card's bills, spending and room left under its row.

## [0.9.0]

Needs server 0.33.

- Spending limit: the most everyday spending (cards and debit together) can be each month and
  keep within the plan, at the top of Insights, with how far over or under the last three months
  ran and what's left this month per week. Today shows this month against it, and the weekly
  summary mentions it.

## [0.8.0]

Needs server 0.32 for the new parts of Insights.

- Insights matches the web: a month picker; everyday spending with the same month last year;
  bills, money in and in minus out; pace with what's left after bills, what's still to come (and
  how much lands on cards), and the last seven days; 0% payoff progress; coming up; suggestions
  that open to each month's actual amounts with a small chart; where it went with the usual and
  last year; what changed; top merchants; charts of everyday spending and in minus out by month;
  and money managed for others.
- Tap a category (or "See the charges" on a suggestion) for its own screen: twelve months, this
  month's merchants against their usual, and the charges.
- Weekly summary (More → Weekly summary): a Sunday evening notification with the week's spending,
  the month's pace, what's left after bills and anything coming up. Off until turned on.
- Notifications show the app's logo in its blue.

## [0.7.0]

- Coming up: the next yearly charge (a membership or renewal) shows on Today a few weeks ahead,
  and Insights lists every one due in the next 45 days. Needs server 0.31.

## [0.6.1]

- Today leads with the bills account balance, then First half remaining and Second half
  remaining with what's still owed, as on the web. "Safe to send today" and the lowest point
  are under More → What can I pay?.
- The Cards tab shows a small copy of each card (its colors, name and last digits) instead of a
  color swatch.

## [0.6.0]

Best with server 0.30; on an older server the new parts show what they can.

- Five tabs: Today, Month, Cards, Insights, More. "What can I pay?" moved under More (Today's
  balance card still opens it).
- Cards tab: the card stack, then each card with what to pay, the due date and its statement or
  payoff plan, and the reminder setting.
- Card payment reminders: around 8 AM, on the due date and optionally 1, 3 or 5 days before.
  A card already paid for the cycle is skipped. Tapping one opens the Cards tab. Off until turned
  on in the Cards tab or under More.
- Insights tab: this month's pace against a usual month, the suggestions (tap one for the
  details and charges behind it), and where the money went.
- Today is lighter: one line for the cards and the top suggestion, each opening its tab.

## [0.5.1]

- Cards can be thrown off either side of the screen. A swipe or quick flick sends the front card
  off the way it was moving, and it eases in behind the others from that side, instead of
  swinging back across to the right.

## [0.5.0]

Needs server 0.28 or later; on an older server these simply don't show.

- Card stack on Today: an All cards summary in front (what to pay this cycle, next due date, and
  the balance split into on statements and new since), then each card in the color picked on the
  web. Swipe the front card either way, or tap it, and it slides to the back.
- Review: a "to review" row on Today opens the charges that look like bill payments (Review and
  record, then Confirm with the bank's amount and date, or Not this) and the payments recorded on
  their own (Undo).
- Everyday spending on Today: this month against your average, and the top categories.
- Payments recorded on their own from the bank read "Paid … · auto". "Free after month" is now
  "Second half remaining", as on the web.

## [0.4.0]

- Bill reminders (More → Bill reminders): a notification around 8 AM on the day a bill is due, or
  one or two days before. Off unless turned on. Bills already recorded, or waiting to send, are
  skipped, and it works from the saved copy when offline.

## [0.3.3]

- Checks for an update every time the app opens fresh, as the Kairos app does, so a new release
  shows its badge right away.

## [0.3.2]

- The QR scanner is now inside the app (CameraX and ZXing, both open source), so it works without
  Google Play services. It asks for the camera only when you tap Scan QR code.

## [0.3.1]

- Update badge, as in the Kairos app: a blue dot on the More tab, an "Update available" row and a
  "New" pill on App version, and a notification once per new version that opens the Update screen.
- New Update screen: installed version, what's new, download & install, check for updates.
- Checks at launch and in the background about every two hours; the last result is kept if a check
  fails.

## [0.3.0]

- New design: Today, Month, Plan and More tabs, Figtree type and Phosphor icons.
- Recording is now pick, type on a number pad, Review, Confirm. The date can be picked from a calendar.
- Plan tab: the bills balance walked forward with a slider for "if I pay today".
- Appearance: light, dark or follow the phone, and six accent colors (Cobalt by default).
- New app icon.

## [0.2.0]

- What's kept on the phone (unsent changes, refused ones, the last copy of each month) is now in a
  Room database. Anything waiting from 0.1.x is moved across on first launch.
- Check for updates no longer shows an error when no release has been published.

## [0.1.1]

- Scan the web's QR code from inside the app (Scan QR code on the first screen). Phone cameras
  don't open `budget://` links.

## [0.1.0]

- First version: add this phone with a code or QR, see this month, record payments with a confirm
  step, update the bills balance, and see what's safe to send.
- Works offline: changes wait on the phone and send when it's back.
- Checks for updates and installs them from inside the app.
