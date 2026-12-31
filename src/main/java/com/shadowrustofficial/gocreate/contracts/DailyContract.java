package com.shadowrustofficial.gocreate.contracts;
public record DailyContract(String id,String persona,String title,String description,String objectiveType,int targetCount,int rewardExperience,String requiredItemId) {
 public DailyContract {if(targetCount<1)throw new IllegalArgumentException("Contract target must be positive");if(rewardExperience<0)throw new IllegalArgumentException("Contract reward cannot be negative");if((objectiveType.equals("delivery")||objectiveType.equals("salvage"))&&(requiredItemId==null||requiredItemId.isBlank()))throw new IllegalArgumentException("Delivery contracts require an item id");}
 public DailyContract(String id,String persona,String title,String description,String objectiveType,int targetCount,int rewardExperience){this(id,persona,title,description,objectiveType,targetCount,rewardExperience,null);}
}
