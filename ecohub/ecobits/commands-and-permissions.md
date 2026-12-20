---
title: "Commands and Permissions"
sidebar_position: 3
---

These are every EcoBits command and the permission node each one needs. `<currency>` stands for any command alias you set in a currency's `commands` list, so a `crystals` currency gives you `/crystals pay`, `/crystals top`, and the rest.

| Command | Description | Permission |
| --- | --- | --- |
| `/ecobits` | The base command. | `ecobits.command.ecobits` |
| `/ecobits reload` | Reload the plugin. | `ecobits.command.reload` |
| `/<currency>` | Access the currency commands below. | `ecobits.command.<id>` |
| `/<currency> pay <player> <amount>` | Pay a player. | `ecobits.command.pay` |
| `/pay <player> <amount>` | Pay a player in the Vault currency. Only registered when `pay-command: true` in `config.yml`. | `ecobits.command.pay` |
| `/<currency> balance` | Get your balance. | `ecobits.command.balance` |
| `/<currency> get <player>` | Get another player's balance. | `ecobits.command.get` |
| `/<currency> give <player> <amount>` | Give a currency. | `ecobits.command.give` |
| `/<currency> givesilent <player> <amount>` | Give a currency silently. | `ecobits.command.givesilent` |
| `/<currency> reset <player\|all>` | Reset a player's balance, or every player's with `all`. | `ecobits.command.reset` |
| `/<currency> set <player> <amount>` | Set a player's balance. | `ecobits.command.set` |
| `/<currency> take <player> <amount>` | Take a currency. | `ecobits.command.take` |
| `/<currency> takesilent <player> <amount>` | Take a currency silently. | `ecobits.command.takesilent` |
| `/<currency> top [page]` | Show the leaderboard for the currency, 10 players a page. Only works with `leaderboard.enabled: true`. | `ecobits.command.top` |

Every currency command also works under `/ecobits`, with the currency ID after the player, or first for `balance` and `top`: `/ecobits give <player> <id> <amount>`, `/ecobits reset <player|all> <id>`, `/ecobits balance <id>`, `/ecobits top <id> [page]`.

`/ecobits`, `pay` and `balance` are for everyone by default, and the rest are for operators. `ecobits.command.*` grants every command except `top` and the per-currency `ecobits.command.<id>`, and `ecobits.*` grants the same.

<hr/>

## Where to go next

- **Set up the aliases:** the `commands` list in the [How to Make a Currency](how-to-make-a-currency) walkthrough.
- **Display balances:** every placeholder on the [PlaceholderAPI](placeholderapi) page.
- **Global settings:** the [Plugin Config](plugin-config) reference.
