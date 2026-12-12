//Find the parts of the page that this file changes
const messageEl = document.getElementById("message");

//filters
const filtersForm = document.getElementById("filters-form");
const filterInput = document.getElementById("filter-input");
const startDateInput = document.getElementById("start-date");
const endDateInput = document.getElementById("end-date");
const categoryInputs = document.querySelectorAll("#category-filters input");

//calendar
const monthLabel = document.getElementById("month-label");
const calendarDays = document.getElementById("calendar-days");
const previousMonthBtn = document.getElementById("previous-month-btn");
const nextMonthBtn = document.getElementById("next-month-btn");

//entry form
const entryForm = document.getElementById("entry-form");
const entryFormHeading = document.getElementById("entry-form-heading");
const entryTitleInput = document.getElementById("entry-title");
const entryDateInput = document.getElementById("entry-date");
const entryStartTimeInput = document.getElementById("entry-start-time");
const entryEndTimeInput = document.getElementById("entry-end-time");
const entryTypeInput = document.getElementById("entry-type");
const entryNotesInput = document.getElementById("entry-notes");
const saveEntryBtn = document.getElementById("save-entry-btn");
const cancelEditBtn = document.getElementById("cancel-edit-btn");

//entry list
const entriesEl = document.getElementById("entries");
const entriesEmpty = document.getElementById("entries-empty");

//The entry being edited
let shownEntry = null;

const today = new Date();
let shownMonth = new Date(today.getFullYear(), today.getMonth(), 1);

function showMessage(message) {
    messageEl.textContent = message || "";
}

function makeButton(text, onClick) {
    const buttonEl = document.createElement("button");
    buttonEl.type = "button";
    buttonEl.textContent = text;
    buttonEl.addEventListener("click", onClick);
    return buttonEl;
}

//getting data from server (java)
async function getJson(path) {
    let response;
    let data;

    try {
        response = await fetch(path);
        data = await response.json();
    } catch (err) {
        showMessage("Could not reach server: " + err);
        return null;
    }

    if (!response.ok || data.status !== "SUCCESS") {
        showMessage(data.message || "Request failed.");
        return null;
    }

    return data;
}

//to send fields to the server
async function postFields(path, fields) {
    let response;
    let data;

    try {
        response = await fetch(path, {
            method: "POST",
            body: new URLSearchParams(fields)
        });

        //when remove returns an empty body
        const text = await response.text();

        if (text === "") {
            data = { status: "SUCCESS", message: "" };
        } else {
            data = JSON.parse(text);
        }
    } catch (err) {
        showMessage("Could not reach server: " + err);
        return null;
    }

    if (!response.ok || data.status !== "SUCCESS") {
        showMessage(data.message || "Request failed.");
        return null;
    }

    return data;
}

//Date -> YYYY-MM-DD
function dateString(date) {
    const year = String(date.getFullYear()).padStart(4, "0");
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return year + "-" + month + "-" + day;
}

//Set the date range to the month being shown
function setMonthRange() {
    const lastDay = new Date(
        shownMonth.getFullYear(), shownMonth.getMonth() + 1, 0);

    startDateInput.value = dateString(shownMonth);
    endDateInput.value = dateString(lastDay);
}

//draw the calendar state
function renderCalendarState(entries) {
    entriesEl.textContent = "";

    for (const entry of entries) {
        const entryEl = document.createElement("li");

        const titleEl = document.createElement("strong");
        titleEl.textContent = "[" + entry.type + "] " + entry.title;
        entryEl.appendChild(titleEl);

        const detailsEl = document.createElement("p");
        detailsEl.textContent = entry.date + ": "
            + entry.startTime + " - " + entry.endTime;
        entryEl.appendChild(detailsEl);

        if (entry.notes !== "") {
            const notesEl = document.createElement("p");
            notesEl.className = "entry-notes";
            notesEl.textContent = entry.notes;
            entryEl.appendChild(notesEl);
        }

        entryEl.appendChild(
            makeButton("Edit", () => handleEdit(entry)));
        entryEl.append(" ");
        entryEl.appendChild(
            makeButton("Delete", () => handleDelete(entry)));

        entriesEl.appendChild(entryEl);
    }

    entriesEmpty.hidden = entriesEl.children.length > 0;
    renderMonth(entries);
}

//draw months
function renderMonth(entries) {
    monthLabel.textContent = shownMonth.toLocaleDateString("en-US", {
        month: "long",
        year: "numeric"
    });

    calendarDays.textContent = "";

    const year = shownMonth.getFullYear();
    const month = shownMonth.getMonth();
    const firstWeekday = shownMonth.getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();

    //Days before the first of the month are left empty
    let day = 1 - firstWeekday;

    for (let row = 0; row < 6; row++) {
        const rowEl = document.createElement("tr");

        for (let column = 0; column < 7; column++) {
            const cellEl = document.createElement("td");

            if (day >= 1 && day <= daysInMonth) {
                const date = dateString(new Date(year, month, day));

                //Count entries on this date
                let count = 0;
                for (const entry of entries) {
                    if (entry.date === date) {
                        count++;
                    }
                }

                let text = String(day);
                if (count > 0) {
                    text += " (" + count + ")";
                }

                const buttonEl = makeButton(
                    text, () => handleDayClick(date));

                //Highlight the selected date
                if (startDateInput.value === date
                    && endDateInput.value === date) {
                    buttonEl.className = "selected-date";
                }

                //for today and dates with entries
                buttonEl.dataset.date = date;
                if (count > 0) {
                    buttonEl.classList.add("has-entries");
                }

                cellEl.appendChild(buttonEl);
            }

            rowEl.appendChild(cellEl);
            day++;
        }

        calendarDays.appendChild(rowEl);
    }

    highlightToday();
}

//Get entries using the filters
async function showCalendarPage() {
    const rangeData = await getJson(
        "/entry/between?startDate=" + encodeURIComponent(startDateInput.value)
        + "&endDate=" + encodeURIComponent(endDateInput.value));

    if (!rangeData) {
        return;
    }

    const filterData = await getJson(
        "/entry/filter?filter=" + encodeURIComponent(filterInput.value));

    if (!filterData) {
        return;
    }

    //Get entries for each checked category
    const entriesByType = new Set();

    for (const input of categoryInputs) {
        if (input.checked) {
            const typeData = await getJson(
                "/entry/type?type=" + encodeURIComponent(input.value));

            if (!typeData) {
                return;
            }

            for (const entry of typeData.entries) {
                entriesByType.add(JSON.stringify(entry));
            }
        }
    }

    //Get entries matching the keyword
    const entriesByFilter = new Set();

    for (const entry of filterData.entries) {
        entriesByFilter.add(JSON.stringify(entry));
    }

    //Keep entries that match all filters
    const entries = [];

    for (const entry of rangeData.entries) {
        const key = JSON.stringify(entry);

        if (entriesByType.has(key) && entriesByFilter.has(key)) {
            entries.push(entry);
        }
    }

    renderCalendarState(entries);
}

//reset the form for adding
function resetEntryForm() {
    shownEntry = null;
    entryForm.reset();

    entryDateInput.value = startDateInput.value;
    entryFormHeading.textContent = "Add Entry";
    saveEntryBtn.textContent = "Add Entry";
    cancelEditBtn.hidden = true;
}

async function handleFilter(event) {
    event.preventDefault();

    showMessage("");
    await showCalendarPage();
}

async function handleDayClick(date) {
    //use the selected date when adding
    if (shownEntry === null) {
        entryDateInput.value = date;
    }

    startDateInput.value = date;
    endDateInput.value = date;

    showMessage("");
    await showCalendarPage();
}

async function handlePreviousMonth() {
    shownMonth.setMonth(shownMonth.getMonth() - 1);
    setMonthRange();

    showMessage("");
    await showCalendarPage();
}

async function handleNextMonth() {
    shownMonth.setMonth(shownMonth.getMonth() + 1);
    setMonthRange();

    showMessage("");
    await showCalendarPage();
}

function handleEdit(entry) {
    shownEntry = entry;

    //Fill form with the entry's fields
    entryTitleInput.value = entry.title;
    entryDateInput.value = entry.date;
    entryStartTimeInput.value = entry.startTime;
    entryEndTimeInput.value = entry.endTime;
    entryTypeInput.value = entry.type;
    entryNotesInput.value = entry.notes;

    entryFormHeading.textContent = "Edit Entry";
    saveEntryBtn.textContent = "Save Changes";
    cancelEditBtn.hidden = false;

    showMessage("");

    //go to the form when editing
    entryFormHeading.scrollIntoView({ behavior: "smooth", block: "start" });
    entryTitleInput.focus({ preventScroll: true });
}

function handleCancelEdit() {
    resetEntryForm();
    showMessage("");
}

async function handleSave(event) {
    //prevents default page reload
    event.preventDefault();

    let data;

    if (shownEntry === null) {
        //add a new entry
        data = await postFields("/entry/add", {
            title: entryTitleInput.value,
            date: entryDateInput.value,
            startTime: entryStartTimeInput.value,
            endTime: entryEndTimeInput.value,
            type: entryTypeInput.value,
            notes: entryNotesInput.value
        });
    } else {
        //edit the entry being shown
        data = await postFields("/entry/edit", {
            "old.title": shownEntry.title,
            "old.date": shownEntry.date,
            "old.startTime": shownEntry.startTime,
            "old.endTime": shownEntry.endTime,
            "old.type": shownEntry.type,
            "old.notes": shownEntry.notes,

            "new.title": entryTitleInput.value,
            "new.date": entryDateInput.value,
            "new.startTime": entryStartTimeInput.value,
            "new.endTime": entryEndTimeInput.value,
            "new.type": entryTypeInput.value,
            "new.notes": entryNotesInput.value
        });
    }

    if (data) {
        resetEntryForm();
        showMessage(data.message);
        await showCalendarPage();
    }
}

async function handleDelete(entry) {
    const data = await postFields("/entry/remove", {
        title: entry.title,
        date: entry.date,
        startTime: entry.startTime,
        endTime: entry.endTime,
        type: entry.type,
        notes: entry.notes
    });

    if (data) {
        //Stop editing if this entry was deleted
        if (shownEntry !== null
            && JSON.stringify(shownEntry) === JSON.stringify(entry)) {
            resetEntryForm();
        }

        showMessage("Entry deleted.");
        await showCalendarPage();
    }
}

//for forms
filtersForm.addEventListener("submit", handleFilter);
entryForm.addEventListener("submit", handleSave);

//for category checkboxes
for (const input of categoryInputs) {
    input.addEventListener("change", handleFilter);
}

//for buttons
previousMonthBtn.addEventListener("click", handlePreviousMonth);
nextMonthBtn.addEventListener("click", handleNextMonth);
cancelEditBtn.addEventListener("click", handleCancelEdit);

//at start
setMonthRange();
resetEntryForm();
entryDateInput.value = dateString(today);
renderMonth([]);
showCalendarPage();

//highlight today's date using the current local date
function highlightToday() {
    const currentDate = new Date();
    const currentDateString = dateString(currentDate);

    document.getElementById("today-label").textContent = currentDate.toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric", year: "numeric" });

    for (const button of calendarDays.querySelectorAll("button")) {
        button.classList.toggle("today-date", button.dataset.date === currentDateString);
    }
}

async function handleTodayClick() {
    const currentDate = new Date();
    shownMonth = new Date(currentDate.getFullYear(), currentDate.getMonth(), 1);
    await handleDayClick(dateString(currentDate));
}

async function handleResetFilters() {
    filterInput.value = "";

    for (const input of categoryInputs) {
        input.checked = true;
    }

    setMonthRange();
    showMessage("");
    await showCalendarPage();
}

//for the new buttons
document.getElementById("today-btn").addEventListener("click", handleTodayClick);
document.getElementById("reset-filters-btn").addEventListener("click", handleResetFilters);

//update today if the page stays open
setInterval(highlightToday, 60000);

//research preview
const loadOpportunitiesBtn = document.getElementById("load-opportunities-btn");
const opportunitiesForm = document.getElementById("opportunities-form");
const opportunitiesList = document.getElementById("opportunities-list");
const opportunityStatus = document.getElementById("opportunity-status");
const importSelectedBtn = document.getElementById("import-selected-btn");
let previewItems = [];

function updateImportButton() {
    const selected = opportunitiesList.querySelectorAll("input:checked:not(:disabled)").length;
    importSelectedBtn.disabled = selected === 0;
    importSelectedBtn.textContent = selected === 0 ? "Import Selected" : "Import Selected (" + selected + ")";
}

//Show source text without inserting HTML from the feed
function renderOpportunityPreview() {
    opportunitiesList.textContent = "";

    for (const item of previewItems) {
        const itemEl = document.createElement("li");
        const labelEl = document.createElement("label");
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.value = item.id;
        checkbox.checked = item.selected === true;
        checkbox.disabled = item.alreadyAdded;
        checkbox.addEventListener("change", updateImportButton);

        const titleEl = document.createElement("span");
        titleEl.textContent = item.entry.title;
        labelEl.append(checkbox, titleEl);
        itemEl.appendChild(labelEl);

        const dateEl = document.createElement("p");
        dateEl.className = "opportunity-date";
        dateEl.textContent = item.entry.date + " | " + (item.allDay ? "All day" : item.entry.startTime + " - " + item.entry.endTime + " PT");
        itemEl.appendChild(dateEl);

        const linkEl = document.createElement("a");
        linkEl.href = item.url;
        linkEl.target = "_blank";
        linkEl.rel = "noopener noreferrer";
        linkEl.textContent = "View source";
        itemEl.appendChild(linkEl);

        if (item.alreadyAdded) {
            const addedEl = document.createElement("span");
            addedEl.className = "opportunity-added";
            addedEl.textContent = "Already in calendar";
            itemEl.appendChild(addedEl);
        }

        const detailsEl = document.createElement("details");
        const summaryEl = document.createElement("summary");
        summaryEl.textContent = "Details";
        const notesEl = document.createElement("p");
        notesEl.textContent = item.entry.notes;
        detailsEl.append(summaryEl, notesEl);
        itemEl.appendChild(detailsEl);
        opportunitiesList.appendChild(itemEl);
    }

    opportunitiesForm.hidden = previewItems.length === 0;
    updateImportButton();
}

async function handleLoadOpportunities() {
    loadOpportunitiesBtn.disabled = true;
    opportunitiesForm.hidden = true;
    opportunityStatus.textContent = "Loading UW's public research calendar...";

    try {
        const data = await getJson("/opportunities/preview");
        if (!data) {
            opportunityStatus.textContent = "The preview could not be loaded. You can still add entries manually.";
            return;
        }

        previewItems = data.items;
        renderOpportunityPreview();
        opportunityStatus.textContent = previewItems.length === 0 ? "The source has no supported dated items right now." : "Choose items to import. Nothing is added until you select Import Selected.";
    } finally {
        loadOpportunitiesBtn.disabled = false;
    }
}

async function handleImportOpportunities(event) {
    event.preventDefault();

    const selected = Array.from(opportunitiesList.querySelectorAll("input:checked:not(:disabled)"));
    if (selected.length === 0) {
        return;
    }

    loadOpportunitiesBtn.disabled = true;
    importSelectedBtn.disabled = true;
    opportunitiesForm.querySelectorAll("input").forEach(input => input.disabled = true);
    const importedDates = [];
    let added = 0;
    let skipped = 0;
    let failed = 0;

    try {
        for (const checkbox of selected) {
            const item = previewItems.find(item => item.id === checkbox.value);
            const data = await postFields("/opportunities/import", { id: item.id });

            if (data) {
                item.alreadyAdded = true;
                item.selected = false;
                if (data.added) {
                    added++;
                    importedDates.push(data.entry.date);
                } else {
                    skipped++;
                }
            } else {
                item.selected = true;
                failed++;
            }
        }

        //Show the dates that were imported
        if (importedDates.length > 0) {
            importedDates.sort();
            const firstDate = importedDates[0];
            const parts = firstDate.split("-").map(Number);
            shownMonth = new Date(parts[0], parts[1] - 1, 1);
            startDateInput.value = firstDate;
            endDateInput.value = importedDates[importedDates.length - 1];
            filterInput.value = "";
            for (const input of categoryInputs) {
                input.checked = true;
            }
            await showCalendarPage();
        }

        opportunityStatus.textContent = "Imported " + added + ". Already in calendar: " + skipped + "." + (failed > 0 ? " Could not import " + failed + "; select Import Selected to retry." : "");
    } finally {
        loadOpportunitiesBtn.disabled = false;
        renderOpportunityPreview();
    }
}

//for the preview buttons
loadOpportunitiesBtn.addEventListener("click", handleLoadOpportunities);
opportunitiesForm.addEventListener("submit", handleImportOpportunities);
