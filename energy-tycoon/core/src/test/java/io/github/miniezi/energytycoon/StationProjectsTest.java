package io.github.miniezi.energytycoon;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StationProjectsTest {
 @Test void budgets(){for(var p:StationProjects.PROJECTS){assertTrue(StationProjects.estimate(p,StationProjects::nominalPrice)>0);assertTrue(p.width()>16);assertTrue(p.license()<Progression.count());}}
 @Test void missing(){assertEquals(-1,StationProjects.estimate(StationProjects.PROJECTS.get(0),id->-1));}
 @Test void sum(){assertEquals(309,StationProjects.estimate(StationProjects.PROJECTS.get(0),id->1));}
}
