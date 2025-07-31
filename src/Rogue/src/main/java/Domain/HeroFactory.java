package Domain;

import Data.HeroData;
import Domain.Hero;

public class HeroFactory {
    public static Hero createHeroFromSave(HeroData heroData) {
        Hero hero = new Hero(
                heroData.getHp(),
                heroData.getMaxHp(),
                heroData.getDamage(),
                heroData.getAgility(),
                heroData.getX(),
                heroData.getY()
        );
        return hero;
    }
}