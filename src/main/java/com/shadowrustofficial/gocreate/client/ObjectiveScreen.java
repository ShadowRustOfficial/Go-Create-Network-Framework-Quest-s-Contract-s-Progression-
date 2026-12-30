package com.shadowrustofficial.gocreate.client;
import com.shadowrustofficial.gocreate.progression.*;import net.minecraft.client.gui.GuiGraphics;import net.minecraft.client.gui.screens.Screen;import net.minecraft.network.chat.Component;import java.util.List;
public final class ObjectiveScreen extends Screen {
 private int scroll;private ObjectiveDefinition selected;private String tab="OBJECTIVES";
 public ObjectiveScreen(){super(Component.literal("Go Create Civilisation"));}
 @Override protected void init(){int left=(width-620)/2;addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("OBJECTIVES"),b->{tab="OBJECTIVES";selected=null;}).bounds(left+18,(height-210)/2-35,120,22).build());addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("DISCOVERIES"),b->{tab="DISCOVERIES";selected=null;}).bounds(left+144,(height-210)/2-35,120,22).build());addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("MESSAGES"),b->{tab="MESSAGES";selected=null;}).bounds(left+270,(height-210)/2-35,120,22).build());}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g,mx,my,partial);int x=(width-620)/2,y=(height-300)/2;
  g.fill(x,y,x+620,y+300,0xF0181B20);g.fill(x,y,x+620,y+3,0xFFB58A48);
  g.drawString(font,"GO CREATE  /  CIVILISATION",x+18,y+14,0xFFE6D5B8,false);
  g.drawString(font,"TIER "+ClientProgressCache.eraTier()+"  •  "+Era.byTier(ClientProgressCache.eraTier()).displayName(),x+18,y+34,0xFFB6BBC3,false);
  g.fill(x+16,y+65,x+370,y+282,0xFF242930);g.fill(x+380,y+65,x+604,y+282,0xFF242930);
  if(tab.equals("OBJECTIVES"))renderObjectives(g,x,y);else if(tab.equals("DISCOVERIES"))renderDiscoveries(g,x,y);else renderMessages(g,x,y);
  super.render(g,mx,my,partial);
 }
 private void renderObjectives(GuiGraphics g,int x,int y){
  List<ObjectiveDefinition> list=ObjectiveRegistry.all().stream().filter(o->o.category()!=ObjectiveCategory.OPTIONAL).toList();
  int rowY=y+76-scroll;
  for(ObjectiveDefinition o:list){if(rowY>y+65&&rowY<y+280){boolean done=ClientProgressCache.complete(o.id());boolean unlocked=o.prerequisites().stream().allMatch(ClientProgressCache::complete);
   g.fill(x+23,rowY,x+362,rowY+43,selected==o?0xFF414B56:0xFF303740);
   g.drawString(font,o.title(),x+33,rowY+7,0xFFF1F0EA,false);
   g.drawString(font,"TIER "+o.era().tier()+"  •  "+(done?"COMPLETE":unlocked?"ACTIVE":"LOCKED"),x+33,rowY+24,done?0xFF8EC69A:unlocked?0xFFD8B77C:0xFF9299A3,false);
  }rowY+=50;}
  g.drawString(font,"OBJECTIVE DETAILS",x+392,y+78,0xFFE6D5B8,false);
  if(selected==null)g.drawWordWrap(font,Component.literal("Select an objective to view its requirements, prerequisites, reward and available skip cost."),x+392,y+101,194,0xFFD1D4D8);
  else{g.drawString(font,selected.title(),x+392,y+102,0xFFFFFFFF,false);g.drawWordWrap(font,Component.literal(selected.description()),x+392,y+120,194,0xFFD1D4D8);g.drawString(font,"REWARD  "+selected.reward().experiencePoints()+" XP",x+392,y+188,0xFFB6CDAF,false);g.drawString(font,selected.skippable()?"SKIP  "+selected.skipExperiencePoints()+" XP":"NOT SKIPPABLE",x+392,y+207,0xFFD8B77C,false);}
  g.drawString(font,"Scroll to browse • Server validates all progress",x+24,y+286,0xFF9299A3,false);
 }
 private void renderDiscoveries(GuiGraphics g,int x,int y){g.drawString(font,"DISCOVERY JOURNAL",x+30,y+83,0xFFE6D5B8,false);g.drawString(font,"Recorded discoveries: "+ClientProgressCacheDiscoveryCount(),x+30,y+108,0xFFFFFFFF,false);g.drawWordWrap(font,Component.literal("New structures and locations will appear here when discovered by the server-side discovery detector."),x+30,y+132,310,0xFFD1D4D8);}
 private int ClientProgressCacheDiscoveryCount(){return ClientProgressCache.discoveryCount();}
 private void renderMessages(GuiGraphics g,int x,int y){g.drawString(font,"DAILY MESSAGE",x+30,y+83,0xFFE6D5B8,false);String id=ClientProgressCache.contractId();g.drawWordWrap(font,Component.literal(id.isBlank()?"No message has been received yet.":("Contract: "+id.replace('_',' ')+"\nStatus: "+(ClientProgressCache.contractComplete()?"COMPLETE":"IN PROGRESS"))),x+30,y+110,310,0xFFD1D4D8);g.drawWordWrap(font,Component.literal("Use /gocreate contract to read the current contract and its details."),x+30,y+165,310,0xFF9299A3);}
 @Override public boolean mouseClicked(double mx,double my,int button){if(super.mouseClicked(mx,my,button))return true;if(tab.equals("OBJECTIVES")){int x=(width-620)/2,y=(height-300)/2;int rowY=y+76-scroll;for(ObjectiveDefinition o:ObjectiveRegistry.all().stream().filter(v->v.category()!=ObjectiveCategory.OPTIONAL).toList()){if(mx>=x+23&&mx<=x+362&&my>=rowY&&my<=rowY+43){selected=o;return true;}rowY+=50;}}return false;}
 @Override public boolean mouseScrolled(double mx,double my,double dx,double dy){scroll=Math.max(0,Math.min(220,scroll-(int)(dy*24)));return true;}
 @Override public boolean isPauseScreen(){return false;}
}
