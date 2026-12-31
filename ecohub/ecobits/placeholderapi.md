---
title: "PlaceholderAPI"
sidebar_position: 2
---

EcoBits exposes every currency through PlaceholderAPI, so you can show balances, leaderboards, and currency details anywhere placeholders work. Swap `<id>` for a currency ID from your `config.yml`, `<place>` for a leaderboard position, and `<format-type>` for a format type. PlaceholderAPI must be installed for these to resolve.

| Placeholder | Description |
| --- | --- |
| `%ecobits_<id>%` | The balance of a specific currency for a player. |
| `%ecobits_<id>_short%` | The balance of a currency, shortened (e.g. 1.2k). |
| `%ecobits_<id>_formatted%` | The formatted balance of a currency (uses the configured format). |
| `%ecobits_<id>_formatted_short%` | The formatted balance, shortened if applicable. |
| `%ecobits_<id>_commas%` | The balance of a currency using comma separators. |
| `%ecobits_<id>_integer%` | The balance truncated to an integer. |
| `%ecobits_<id>_raw%` | The raw numeric balance, with no formatting. |
| `%ecobits_<id>_max%` | The maximum amount for the currency, from config.yml. |
| `%ecobits_<id>_name%` | The display name of the currency, as in config.yml. |
| `%ecobits_<id>_symbol%` | The currency symbol, if configured. |
| `%ecobits_<id>_leaderboard_rank%` | The player's position on the leaderboard for that currency. |
| `%ecobits_<id>_leaderboard_rank_display%` | The player's standing, as `#3` or a top percentage, set in eco's `leaderboards:` config. |
| `%ecobits_<id>_leaderboard_tracked%` | How many players are ranked for the currency. |
| `%ecobits_<id>_leaderboard_top_<place>_name%` | The player name at the given leaderboard position. |
| `%ecobits_<id>_leaderboard_top_<place>_value%` | The balance at the given leaderboard position. |
| `%ecobits_top_<id>_<place>_name%` | The player name at the given leaderboard position. |
| `%ecobits_top_<id>_<place>_amount%` | The balance at that position, using the currency's `decimal-format`. |
| `%ecobits_top_<id>_<place>_amount_<format-type>%` | The balance at that position using a format type (commas, short, formatted, formatted_short, integer, or raw). |

The balance and leaderboard rank placeholders also work for offline players, in plugins that ask PlaceholderAPI for an offline player. An offline player's balance can be up to 30 seconds old when another server changes it. Their rank changes when eco next refreshes the leaderboard, which can take longer.

The leaderboard placeholders only exist while `leaderboard.enabled` is on in [Plugin Config](plugin-config).

<hr/>

## Where to go next

- **Define a currency:** the [How to Make a Currency](how-to-make-a-currency) walkthrough.
- **Commands and permissions:** the full list on the [Commands and Permissions](commands-and-permissions) page.
- **Global settings:** the leaderboard options in the [Plugin Config](plugin-config) reference.
