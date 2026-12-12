# UW Research Calendar

A Java and JavaScript calendar for research events, deadlines, lab schedules,
and personal entries. Entries are stored in memory and are lost when the
server stops.

## Requirements

- JDK 17 or newer
- Make
- A browser
- The included JUnit standalone JAR in `lib/`
- Internet access to load the public research preview
- `zip` to create the submission archive

Run all commands from the ResearchCalendar directory containing the Makefile.

## Compile and Run

```sh
make compile
make run
```

Open [http://localhost:7070/](http://localhost:7070/) in a browser. Stop the
server with Ctrl+C. Keep the terminal running while using the app. If port 7070
is already in use, stop the previous calendar server before starting another one.

## Tests

```sh
make test
```

The tests cover the Entry and Calendar ADTs, the existing HTTP endpoints,
the supported research-feed formats, and selected imports. Import tests use
local sample data so the test suite does not require the public feed to be online.

The suite currently has 35 tests in EntryTest, CalendarSpecTest,
CalendarWebAppTest, ResearchOpportunitiesTest, and OpportunityImportTest.
They check duplicate entries, failed edits without changing the calendar,
filtering, returned-set independence, HTTP validation, feed parsing, and imports
that use the server's saved preview rather than client-supplied entry fields.

To check the frontend, add an entry, edit it, filter by its keyword and category,
click its date, and delete it. Then load the research preview, select two items,
import them, and load the preview again. Only the selected items should be added,
and they should be marked Already in calendar on the next preview.

## Using the Calendar

On a wide screen, the calendar and entry form are side by
side, with the entries below the calendar. The research preview is below them.
On a narrow screen, the sections stack into one column.

- Add an entry with a title, date, start time, end time, and category. Notes
  are optional. Titles cannot be blank, and start time cannot be after end time.
- Select Edit beside an entry, change its fields, then select Save Changes.
  Cancel Edit returns to adding entries. Saving an unchanged entry or a
  duplicate entry is rejected.
- Select Delete to remove an entry.
- Previous Month and Next Month select a full month. Today selects today's date.
  Today's date has a yellow background and a Today label. A selected date is
  blue; if today is selected, it stays yellow with a blue outline. The current
  date follows the browser's local date and refreshes once a minute while the
  page stays open. It is visible when the current month is displayed.
- Click a calendar day to filter to that day. When adding an entry, the form's
  date also changes to that day.
- Category checkboxes, keyword, and inclusive From/To dates filter the list.
  Keyword matching ignores case and searches title and notes. An empty keyword
  matches everything; no checked categories means no results.
- Apply Filters refreshes results. Reset Filters clears the keyword, selects
  all categories, and selects the displayed month.

Entries use one date and minute-precision times. End time may equal start time,
and overlapping entries are allowed. Dates and times entered manually are kept
as entered; the app does not convert them between time zones. If an added entry
is outside the current filters, change the filters or select its month to see it.

## Preview and Import UW Research Events

1. Select Browse UW research events at the top of the page.
2. Select Load Preview.
3. Review the dates, times, Details, and View source links.
4. Check only the items you want to add. Nothing is checked automatically.
5. Select Import Selected. Its label shows how many items are selected.

Loading a preview does not add anything to the calendar. Importing changes the
calendar's displayed date range to show the newly added entries, clears the
keyword, and selects all categories. The status
reports how many items were imported, already present, or could not be imported.
Imported items are marked Already in calendar and cannot be selected again.
After deleting an imported entry, select Load Preview again to make it available
for reimporting. Failed selections remain selected so they can be retried.

The source is the public calendar used by UW's Office of Undergraduate Research:

- Website: [UW Office of Undergraduate Research](https://www.washington.edu/undergradresearch/events/)
- Published feed: [UW public research calendar](https://www.trumba.com/calendars/sea_uaa-our.ics)

This feed contains information sessions, workshops, research community meetings,
and symposium events. It does not access the NetID-protected research-position
database. The preview uses current online data rather than bundled example events.

Dates and times are converted to Pacific Time. Single-day all-day events use
00:00-23:59 and are labeled all-day in the preview and notes. Cancelled items,
recurring templates, multi-day items, and items without supported minute-precision
dates and times are omitted. The calendar does not guess missing dates or times.

Imported notes retain the source description and source link. Keep the source
link to prevent importing the same item again after editing its title or time.
Removing that link can allow reimporting. Refreshing the preview does not overwrite
existing calendar entries when the source changes. There is no background sync.
If the source cannot be loaded, manual calendar features still work.
Both manual and imported entries are stored only for the current server session.
Restarting the server clears the entries and the loaded preview.

## Backend and Design Changes

Entry is an immutable ADT with value equality across all six fields. Calendar
is a mutable set of Entry values; CalendarImpl uses a HashSet and returns copies.
Overlapping entries are allowed. The existing ADTs are unchanged by the importer.

- JSON responses include status and message fields, following structure of hw4
- Edit requests use `old.` and `new.` prefixes for the original and replacement fields.
- The frontend applies category, keyword, and date filters together.
- (AI) The UI adds a plain CSS layout, different highlights for today and the
  selected date, Today, Reset Filters, and a layout that fits smaller screens.
- (AI) A public research feed can be previewed and selected items imported.

The original six request types:

- GET /entry/type
- GET /entry/filter
- GET /entry/between
- POST /entry/add
- POST /entry/edit
- POST /entry/remove

Two endpoints the new (AI) feature:

- GET /opportunities/preview downloads the fixed public UW feed and returns items.
- POST /opportunities/import takes an `id` from the loaded preview. The server
  imports its saved source entry, ignores client-supplied entry fields, and skips
  items already recognized by their source link.

The source reader uses the JDK HTTP client, date/time classes, and HTML text
parser. No additional third-party libraries are required.

## AI Tools Used

I used ChatGPT/Codex for implementation suggestions, code drafts, explanations,
test examples of WebApp, UI changes, the research-import feature, and README wording.
The code was based off of HW4 code, and after I've implemented the basic features,
entry, calendar, js, html, webapp, I used codex to make additive changes for other
features, UI elements, and the webapp tests. I also used Codex to run tests and
debug. Codex helped me a lot with README structure and wording.

## Create the Submission

```sh
make submission
```

This creates submission.zip containing Java sources and tests, frontend files,
the included JUnit JAR, Makefile, and README. Compiled .class files are excluded.
Extract the ZIP into a folder, open a terminal in the extracted folder containing
Makefile, and use the same compile, run, and test commands above.
