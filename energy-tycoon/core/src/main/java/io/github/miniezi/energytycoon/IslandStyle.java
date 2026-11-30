package io.github.miniezi.energytycoon;
public enum IslandStyle {
 CLASSIC("Классический","Зеленый остров с каменным основанием"),
 INDUSTRIAL("Промышленный","Каменная площадка и геометрические дорожки"),
 ROCKY("Скалистый","Каменистый рельеф и обнаженная порода"),
 FARM("Аграрный","Лужайки и аккуратные дорожки");
 public final String title,description;
 IslandStyle(String title,String description){this.title=title;this.description=description;}
}
