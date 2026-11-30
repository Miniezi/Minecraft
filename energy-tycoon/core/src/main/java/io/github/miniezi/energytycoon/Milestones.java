package io.github.miniezi.energytycoon;
import java.util.List;
public final class Milestones {
 private Milestones(){}
 public record Quest(String name,long fe,int license,long reward){}
 public static final List<Quest> QUESTS=List.of(
 new Quest("Первая энергия",100000,0,50),
 new Quest("Первый миллион FE",1000000,0,150),
 new Quest("Паровая промышленность",10000000,1,500),
 new Quest("Топливный комплекс",100000000,2,2500),
 new Quest("Тяжёлая промышленность",1000000000,3,15000),
 new Quest("Атомная эпоха",10000000000L,4,100000),
 new Quest("Термоядерная эпоха",100000000000L,5,500000));
}
