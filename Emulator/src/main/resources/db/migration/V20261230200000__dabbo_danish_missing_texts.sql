-- Dabbo: the texts V20261226133000 defines, in Danish like the rest of the hotel's emulator texts. Only a text that
-- still has the English wording that migration gave it changes, so a text the hotel wrote itself is kept. Idempotent.

UPDATE `emulator_texts` SET `value` = 'Den Habbo findes ikke.'
    WHERE `key` = 'commands.error.cmd_badge.unknown_user' AND `value` = 'Target Habbo does not exist.';
UPDATE `emulator_texts` SET `value` = 'Brug et gyldigt tal!'
    WHERE `key` = 'commands.error.cmd_dance.invalid_dance' AND `value` = 'Please use a valid number!';
UPDATE `emulator_texts` SET `value` = 'Brug et tal mellem 0 og 4'
    WHERE `key` = 'commands.error.cmd_dance.outside_bounds' AND `value` = 'Please use a number between 0 and 4';
UPDATE `emulator_texts` SET `value` = 'Vælg en dans fra 0 til 4!'
    WHERE `key` = 'commands.error.cmd_dance.usage' AND `value` = 'Please specify a dance from 0 to 4!';
UPDATE `emulator_texts` SET `value` = 'Den Habbo findes ikke eller er ikke online.'
    WHERE `key` IN ('commands.error.cmd_empty', 'commands.error.cmd_empty_bots', 'commands.error.cmd_empty_pets')
      AND `value` = 'Target Habbo does not exist or is not online.';
UPDATE `emulator_texts` SET `value` = 'Effekter: rotate, shake, zoom, disco.'
    WHERE `key` = 'commands.error.cmd_roomfx.unknown' AND `value` = 'Effects: rotate, shake, zoom, disco.';
UPDATE `emulator_texts` SET `value` = 'Du kan nu gå på skrå!'
    WHERE `key` = 'commands.succes.cmd_diagonal.enabled' AND `value` = 'You can now walk diagonally!';
UPDATE `emulator_texts` SET `value` = 'Diamanter'
    WHERE `key` = 'seasonal.name.5' AND `value` = 'Diamonds';
UPDATE `emulator_texts` SET `value` = 'Smaragder'
    WHERE `key` = 'seasonal.name.1001' AND `value` = 'Emeralds';
UPDATE `emulator_texts` SET `value` = '%username% prøvede at købe flere styk %itemname% på én gang fra siden %pagename%, som ikke sælges i antal!'
    WHERE `key` = 'scripter.warning.catalog.amount'
      AND `value` = '%username% tried to buy several of %itemname% at once from page %pagename%, which is not sold in quantity!';
UPDATE `emulator_texts` SET `value` = '%username% prøvede at sælge %itemname% for %credits% mønter på markedspladsen!'
    WHERE `key` = 'scripter.warning.marketplace.negative'
      AND `value` = '%username% tried to sell an %itemname% for %credits% credits on the marketplace!';
UPDATE `emulator_texts` SET `value` = 'Det her er receptionsknappen. Den tager dig til hotelvisningen.'
    WHERE `key` = 'nux.step.1' AND `value` = 'This is the hotel view. Come back here to see the news.';
UPDATE `emulator_texts` SET `value` = 'Det her er navigatoren. Herfra kan du besøge andre rum.'
    WHERE `key` = 'nux.step.2' AND `value` = 'Find rooms to visit in the navigator.';
UPDATE `emulator_texts` SET `value` = 'For at tale skriver du bare din besked her.'
    WHERE `key` = 'nux.step.3' AND `value` = 'Type here to talk to the people in the room.';
UPDATE `emulator_texts` SET `value` = 'I chathistorikken kan du læse dine tidligere samtaler igen.'
    WHERE `key` = 'nux.step.4' AND `value` = 'Missed something? The chat history keeps what was said.';
UPDATE `emulator_texts` SET `value` = 'Vil du ændre dit udseende, kan du bruge garderoben.'
    WHERE `key` = 'nux.step.5' AND `value` = 'Change your look whenever you like.';
UPDATE `emulator_texts` SET `value` = 'I kataloget kan du købe møbler til at indrette dit eget rum.'
    WHERE `key` = 'nux.step.6' AND `value` = 'The shop has furni to build your own room with.';
UPDATE `emulator_texts` SET `value` = 'Møbler kan købes for mønter...'
    WHERE `key` = 'nux.step.7' AND `value` = 'These are your credits.';
UPDATE `emulator_texts` SET `value` = '...ænder,'
    WHERE `key` = 'nux.step.8' AND `value` = 'These are your duckets.';
UPDATE `emulator_texts` SET `value` = 'eller diamanter.'
    WHERE `key` = 'nux.step.9' AND `value` = 'These are your diamonds.';
UPDATE `emulator_texts` SET `value` = 'Alle dine venner finder du hernede.'
    WHERE `key` = 'nux.step.10' AND `value` = 'Your friends are here. Add the people you meet.';
UPDATE `emulator_texts` SET `value` = 'Lad os have det sjovt og begynde at udforske hotellet!'
    WHERE `key` = 'nux.step.11' AND `value` = 'That was the tour. Open the navigator and pick a room!';
