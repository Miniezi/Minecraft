package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MilestonesTest {
 @Test void ordered(){long previous=0;for(var q:Milestones.QUESTS){assertTrue(q.fe()>previous);assertTrue(q.reward()>0);previous=q.fe();}}
 @Test void catalog(){var ids=new java.util.HashSet<String>();for(var e:Equipment.CATALOG){assertTrue(ids.add(e.id()));assertTrue(e.price()>0);assertTrue(e.license()>=0&&e.license()<Progression.count());}}
}
