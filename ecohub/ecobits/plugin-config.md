---
title: "Plugin Config"
sidebar_position: 4
---

This is the main `config.yml` for EcoBits, found at `/plugins/EcoBits/config.yml`. It holds your currency definitions plus the global settings for the leaderboard and number shortcuts. Edit it, then run `/ecobits reload` to apply your changes.

:::warning
Changing which currency has `vault: true` applies on `/ecobits reload`, but plugins that looked up the Vault economy at startup keep the old currency until a restart.
:::

## Default config.yml

```yaml
#
# EcoBits
# by Auxilor
#

# Want to use these currencies in other plugins?
# Use the price system and the name of the currency as the ID,
# read more here: https://hub.auxilor.io/wiki/eco/the-price-lookup-system

# Placeholders:
# %ecobits_<id>% - The balance of a certain currency
# %ecobits_<id>_short% - The balance of a certain currency, shortened
# %ecobits_<id>_formatted% - The formatted balance of a certain currency
# %ecobits_<id>_formatted_short% - The formatted balance of a certain currency, shortened
# %ecobits_<id>_commas% - The balance with commas of a certain currency
# %ecobits_<id>_integer% - The balance as integer of a certain currency
# %ecobits_<id>_raw% - The raw balance of a certain currency
# %ecobits_<id>_max% - The max balance of a certain currency
# %ecobits_<id>_name% - The display name of a certain currency
# %ecobits_<id>_symbol% - The symbol of a certain currency
# %ecobits_<id>_leaderboard_rank% - The player's rank of a certain currency
# %ecobits_top_<currency>_<place>_<name/amount>% - The name or balance of the player in a leaderboard position
# %ecobits_top_<currency>_<place>_<name/amount>_<format-type>% - The name or formatted balance of the player in a leaderboard position

# Format types:
# short - Shortened balance
# formatted - Formatted balance (currency.format option)
# formatted_short - Shortened formatted balance (currency.format_short option)
# integer - Integer balance (ex. a balance of 123.45 becomes 123)
# raw - Raw balance
# commas - Deprecated formatted balance

server-id: "main" # Server ID for local currencies over MySQL/MongoDB.

pay-command: false # If true, /pay <player> <amount> pays in the currency registered with vault. The currency must be payable.

leaderboard:
  # You can disable the top leaderboard if you don't want it.
  enabled: true

  # Leaderboards are refreshed on a schedule by eco, shared across every plugin.
  # Configure the refresh interval and retained entries in eco's config.yml, under `leaderboards:`.

# Shortcut names for short currency format, ordered by magnitude.
shortcuts: ["", "k", "M", "B", "T", "P", "E"]

currencies:
  - id: crystals # The ID of the currency.
    name: "Crystals" # The name of the currency.
    symbol: "❖"
    prefix: "" # The prefix shown before messages about this currency, e.g. "&b[Crystals]&r ". Leave blank to use the plugin's default prefix instead.
    default: 0 # The default balance.
    max: -1 # The maximum balance, set to -1 if no max.
    payable: false # If players should be able to use /ecobits pay to pay other players.
    decimal: true # If decimal amounts are allowed in commands, rather than just integer amounts.
    max-decimals: 2 # How many decimals should we allow the players to type in commands.
    vault: false # If this currency should be registered with vault. (Only one currency can be registered with vault).
    local: false # If this currency should not sync between servers.
    balance-shorthand: false # If this currency main command (/crystals) should act as balance command.
    format: "&b%symbol%&a%amount% &b%currency%" # The formatted balance. (Placeholders: %currency%, %amount%, %symbol%).
    format-short: "&b%symbol% %amount%" # The formatted shortened balance. (Placeholders: %currency%, %amount%, %symbol%).
    # A tutorial/examples can be found at: https://docs.oracle.com/javase/tutorial/i18n/format/decimalFormat.html
    decimal-format: "#,##0.00" # The decimal format.
    decimal-format-short: "#,##0.00" # The decimal shortened format.
    commands: # A list of commands dedicated to this currency (for easier paying, checking balance, etc.).
      - crystals
      - ecocrystals
```

<hr/>

## Where to go next

- **Add a currency:** the step-by-step [How to Make a Currency](how-to-make-a-currency) walkthrough.
- **Display balances:** every placeholder on the [PlaceholderAPI](placeholderapi) page.
- **Spend it elsewhere:** the [Price](https://hub.auxilor.io/wiki/eco/the-price-lookup-system) system for using currencies in other eco plugins.
- **Defaults:** the shipped config.yml lives [here](https://github.com/Auxilor/EcoBits/blob/master/eco-core/core-plugin/src/main/resources/config.yml).
