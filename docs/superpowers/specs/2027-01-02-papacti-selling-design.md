# Papacti, built around selling: design

Agreed with the owner question by question on 2027-01-02. Replaces the home feed from earlier specs and builds on `2026-11-15-papacti-sales-v2-design.md`.

## Why

Papacti is the owner's private selling tool. Buyers never use it: they see images posted to Instagram (posts) and, for flash deals, Instagram Stories and Facebook. The app stays offline, with no accounts and no server. Each listing is one plant, one collection entry.

## Step 1: layout

- Three pages: **Sale**, **Collection**, **Menu**. The app opens on Sale; Back from another page goes to Sale.
- **Menu**: "Water today" on top, then tiles for Watering schedule, Lighting, Soil water, Breeding and History. Those screens don't change. Settings is the gear in its header.
- The Home feed goes: next watering, fact of the day and activity posts. Its rules stay in `:core` (`Feed`, `FunFacts`), unused by the app for now.
- Registering is a **+** in Collection's header, opening the same photo-first form. From the wishlist it starts as a wish.
- **8-bit icons**: 16×16, flat colours with a dark outline and no shading, drawn as text in `core/icons/PixelIcon.kt` and painted by `PixelGlyph`. They are papacti's only icon set; the old `Glyphs` is gone. The notification icon stays one colour, which Android requires.

## Step 2: sale types and booking

### Price
The normal price lives on the collection card (`askingPrice`) and only the owner changes it. A plant without a price **can't be marked** in Collection, for sale or for Move. Its own page still moves it.

### Listing
Hold a plant in Collection, mark more, and a menu slides up from the bottom: Basic, Sale, Flash deal, Auction, Move. The **$** on a plant's page opens the same menu. The same hold menu on the Sale page changes the type or takes plants off sale. A plant has exactly one type at a time, and leaves the Collection grid while listed.

| Type | Price | Time |
|---|---|---|
| Basic | Card price | Until removed |
| Sale | 10–50% off: one percentage per event, which a plant can override | A named event with first and last day |
| Flash deal | 10–30% off, default 10%, shared, which a plant can override | 6, 12, 24 or 48 hours from now, default 24 |
| Auction | Open bid (OB) = card price − 10%; each next bid (MB) adds Rp 20.000 | End date and time the owner picks |

Worked-out prices round to the nearest Rp 1.000. Any plant can be auctioned: choosing Auction is what says it is rare.

An event can be set up before it starts. Its plants move to the Sale page straight away, tagged "Starts 1 Mar".

### When time runs out
- Flash deal and seasonal sale: unsold plants go back to Collection at the card price.
- Auction: it waits as "Ended" until the owner enters the result: the winner and final price, or no bids. No bids sends the plant back to Collection at the card price.
- Basic listings stay until removed.

### Booked
Booked keeps the buyer's name, stops the timer, and stays on the Sale page with a tag. **Sold** records the sale. **Release** makes it a Basic listing at the card price. An auction winner is booked until they pay.

### Sale page
- **For sale**: chips All, Basic, Sale, Flash, Auction. Cards carry the type's tag and icon, and the time left ("5h left"). Soonest to end first, Basic last.
- **Sold**: photo cards with the final price, instead of text rows. Not part of Collection. Holding one still changes or deletes the sale.
- The totals card stays on top.

### Data
A Room version bump from 22 with a hand-written migration and a `MigrationTest` case. Listings on sale become Basic; any without a price go back to Collection. Plants, photos and sales are untouched. Prices, limits, end times and ordering are rules in `:core`, with tests.

## Step 3: images and reminders

- Basic, Sale and Auction make a 4:5 post (1080×1350). Flash deals make a story (1080×1920) and a 4:5 post for Facebook. Several marked plants give one image each, for a carousel.
- Every image has the photo, name, type tag and price. Sale and flash add the old price crossed out and the end. Auctions add OB, MB and the closing time.
- Reminders, grouped when plants end together:
  - flash deal: 1 hour before the end, at the end, and at 24 hours into a 48-hour deal, to repost the story
  - auction: 1 hour before closing, and at closing, opening the result screen
  - seasonal sale: the morning it starts and the morning of its last day

## Not doing
Buyer accounts, bidding in the app, a log of every bid, stock counts, and selling pups or cuttings.
