package wocai.cards;

import basemod.abstracts.CustomCard;
import basemod.helpers.TooltipInfo;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.UIStrings;
import wocai.enums.YeLinEnums;
import wocai.util.GeneralUtils;
import wocai.util.TextureLoader;

import java.util.Collections;
import java.util.HashSet;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/** One primary character per card, shared by the tooltip and partner synergies. */
public abstract class CharacterCard extends CustomCard {
    public final CardTags character;

    protected CharacterCard(String id, String name, String image, int cost, String description,
                            CardType type, CardColor color, CardRarity rarity, CardTarget target,
                            CardTags character) {
        super(id, name, TextureLoader.getCardTextureString(GeneralUtils.removePrefix(id), type, image),
                cost, description, type, color, rarity, target);
        this.character = character;
        tags.add(character);
    }

    @Override public List<TooltipInfo> getCustomTooltips() {
        UIStrings text = CardCrawlGame.languagePack.getUIString("wocai:CardCharacter");
        return Collections.singletonList(new TooltipInfo(text.TEXT[0], text.TEXT_DICT.get(character.name())));
    }

    // The roster and the count share one source. Resolve tags after ModTheSpire populates them.
    private static List<CardTags> partnerTags() {
        return Arrays.asList(YeLinEnums.XIAO_QIN, YeLinEnums.SHU_SHA, YeLinEnums.AMY,
                YeLinEnums.XIONG_YAO_YUE, YeLinEnums.ZHUANG_NI, YeLinEnums.GONG_CAI_CAI, YeLinEnums.SU_QIAO);
    }

    public static int partnerSlots() { return partnerTags().size(); }

    /** Pass player.masterDeck.group to count distinct partners, independent of combat copies. */
    public static int countPartners(Iterable<? extends AbstractCard> deck) {
        Set<CardTags> partners = new HashSet<>();
        List<CardTags> roster = partnerTags();
        for (AbstractCard card : deck) {
            if (!(card instanceof CharacterCard)) continue;
            CardTags tag = ((CharacterCard) card).character;
            if (tag != null && roster.contains(tag)) partners.add(tag);
        }
        return partners.size();
    }
}
