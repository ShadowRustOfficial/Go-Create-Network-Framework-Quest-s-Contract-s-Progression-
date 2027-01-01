package com.shadowrustofficial.gocreate.contracts;
public record DailyContract(String id,String persona,String title,String description,String objectiveType,int targetCount,int rewardExperience,String requiredItemId) {
 public DailyContract {if(targetCount<1)throw new IllegalArgumentException("Contract target must be positive");if(rewardExperience<0)throw new IllegalArgumentException("Contract reward cannot be negative");if((objectiveType.equals("delivery")||objectiveType.equals("salvage"))&&(requiredItemId==null||requiredItemId.isBlank()))throw new IllegalArgumentException("Delivery contracts require an item id");}
 public DailyContract(String id,String persona,String title,String description,String objectiveType,int targetCount,int rewardExperience){this(id,persona,title,description,objectiveType,targetCount,rewardExperience,null);}
 public String acceptedReply() {
  return switch (objectiveType) {
   case "delivery" -> "Good. Bring the requested goods to me and I will settle the payment.";
   case "salvage" -> "Excellent. Bring the salvage in one delivery and I will pay for the materials.";
   case "discovery" -> "Then take the expedition. Report back once you have uncovered the requested locations.";
   case "colony" -> "A promising agreement. Establish the settlement and send word when it is founded.";
   case "production" -> "Agreed. Keep the workshop running and I will pay once the production target is met.";
   case "combat" -> "Understood. Deal with the hostile threat and return when the roads are safe.";
   case "military" -> "Good. Demonstrate command of your unit and the contract will be honoured.";
   case "research" -> "Then continue your studies. Bring me proof when the next milestone is complete.";
   default -> "The agreement is accepted. Complete the requested work and return for payment.";
  };
 }
 public String declinedReply() {
  return switch (objectiveType) {
   case "delivery", "salvage" -> "No trade, then. I will keep the goods for another buyer.";
   case "discovery" -> "The expedition will have to wait. I will find another explorer.";
   case "colony" -> "A shame. I will approach another settlement founder.";
   case "production" -> "Very well. I will find another workshop for the order.";
   case "combat", "military" -> "Understood. I will seek another capable hand for this work.";
   case "research" -> "No problem. I will ask another researcher to take the commission.";
   default -> "Very well. Perhaps we will do business another time.";
  };
 }
 public String completedReply() {
  return switch (objectiveType) {
   case "delivery" -> "The goods are all here. A fair trade, and your payment is ready.";
   case "salvage" -> "That is the full salvage order. The materials are accepted and payment is yours.";
   case "discovery" -> "Your survey is complete. Those discoveries will be valuable to our maps.";
   case "colony" -> "The settlement is established. You have my thanks for laying its foundations.";
   case "production" -> "The production target is met. The workshop has delivered exactly what I needed.";
   case "combat" -> "The threat has been dealt with. The roads should be safer now.";
   case "military" -> "Your command has been proven. The military commission is complete.";
   case "research" -> "Your research has advanced. That is the evidence I needed.";
   default -> "The work is complete. Thank you for honouring our agreement.";
  };
 }
}
