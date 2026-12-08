package OutpostMeridian.model;

import OutpostMeridian.model.items.Equipment;

import java.util.ArrayList;
import java.util.List;

public class Inventory {

   private int credits;
   private List<InventorySlot> slots;

   private Equipment mainHand;
   private Equipment offHand;

   private final int MAX_SLOTS = 160;
   private final double MAX_WEIGHT = 60.0;

   public Inventory() {
      this.credits = 500;
      this.slots = new ArrayList<>();
      this.mainHand = null;
      this.offHand = null;


      for (int i = 1; i <= MAX_SLOTS; i++) {

         boolean unlockedFromStart = i <= 40;
         slots.add(new InventorySlot(i, null, 0, unlockedFromStart));
      }
   }

   public int getCredits() {
      return credits;
   }

   public void setCredits(int credits) {
      this.credits = credits;
   }

   public void addCredits(int amount) {
      if (amount > 0) {
         credits += amount;
      }
   }

   public boolean spendCredits(int amount) {

      if (amount > 0 && this.credits >= amount) {
         this.credits -= amount;
         return true;
      }
      return false;
   }

   public List<InventorySlot> getSlots() {
      return slots;
   }

   public Equipment getMainHand() {
      return mainHand;
   }

   public void setMainHand(Equipment mainHand) {
      this.mainHand = mainHand;
   }

   public Equipment getOffHand() {
      return offHand;
   }

   public void setOffHand(Equipment offHand) {
      this.offHand = offHand;
   }

   public int getMAX_SLOTS() {
      return MAX_SLOTS;
   }

   public double getMAX_WEIGHT() {
      return MAX_WEIGHT;
   }
}