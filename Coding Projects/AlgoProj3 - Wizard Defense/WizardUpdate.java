import java.util.ArrayList;
/*#
* Full Name: Avni Adiga
* Period: 2
* Teacher's Name: David Gumminger
* Date of this Submission:
* ---------------------------------------------------------------------------------
* Daily Log: Each day you work on your program, add an entry to this table with
* the date and a short description on what work you did. You should update this
* table EVERY DAY before you submit your work to the Daily Storage area in CodeHS.
* One example entry is provided
*
* Date: Work Done
* 10/15 (EXAMPLE)I changed the code to shoot all of my missiles at the closest
* goblin. I then started to work on a sorting method to decide which
* goblin is the best to shoot at.
*
* 10/23 I worked on making sure that algor shoots all his missiles and changed my
* approach for how I defeated each goblin.
*
* 10/27 I worked on optimizing the use of my missiles at different goblins even
* even if there were less than 3 goblins. I also decided the order of
* upgrades to buy.
*
* 10/29 I wasn't here.
*
* 10/30 I made the missiles target the goblins that were closest to me and
* and were archers.
*
* 11/4 Instead of targeting one type manually, I created an array that assigns
* them a threat score and sorted the goblins based on that order.
*
* 11/5 My sorting method wasn't working, so I worked on fixing that and debugging
* in general. I also revised the order of updates I was planning to buy. I
* also factored in distance, speed, and damage as a threat in my sorting
* algorithm
*
* ---------------------------------------------------------------------------------
* Results of your Program:
* Last level reached:
* Coins remaining if all levels cleared:
* ---------------------------------------------------------------------------------
* Brief Explanation of your strategy for deciding which goblin to target and
* which upgrades to purchase. Be sure to explain WHY you made the choices
* you did. YOU MUST INCLUDE AN EXPLANATION ABOUT WHY YOU CHOSE TO USE THE
* SORTING ALGORITHM YOU SELECTED FOR THIS PROJECT.
* Do not let any single line of the comment be longer than this line---------------|.
*
* targeting strategy:
*
* upgrade strategy:
*
* ---------------------------------------------------------------------------------
* Pseudocode for your implementation. This must be detailed enough that an average
* student in this class could take your pseudocode and recreate your full
* implementation in a short period of time. This should resemble your code
* in structure and format.
* Do not let any single line of the comment be longer than this line---------------|.
*
* findTargets:
*
*
* upgradeChoice:
*
*
*
*
*
*/
public class WizardUpdate
{
public static void startLevel()
{
System.out.println("WizardUpdate - resetAndStartLevel() was called.");


}
public static void resetGame()
{
System.out.println("WizardUpdate - resetGame() was called.");
}

public static Goblin[] findTargets(ArrayList<Goblin> goblins, Wizard algor, int numOfMissiles)
{
Goblin[] targets; // You will likely want to shoot as many missiles as you can

targets = new Goblin[numOfMissiles];
double[] threat = new double[goblins.size()];
double[] plannedDamage = new double[goblins.size()];
double algorDamage = algor.getMissileDamage();
for(int i = 0; i < goblins.size(); i++)
{
double distance = goblins.get(i).getDistance();
double speed = goblins.get(i).getSpeed();
double damage = goblins.get(i).getDamage();
if(goblins.get(i).getType().equals("archer"))
{
threat[i] += 168;
}
if(goblins.get(i).getType().equals("spawner"))
{
threat[i] += 1;
}
if(goblins.get(i).getType().equals("fast"))
{
threat[i] += 21;
}
if(goblins.get(i).getType().equals("splitter"))
{
threat[i] += 57;
}
if(goblins.get(i).getType().equals("boss"))
{
threat[i] += 60;
}
if(goblins.get(i).getType().equals("big"))
{
threat[i] += 146;
}
if(goblins.get(i).getType().equals("spawn"))
{
threat[i] += 71;
}
if(goblins.get(i).getType().equals("common"))
{
threat[i] += 146;
}
threat[i] += damage * 13 + speed * 118 + (11791 / (5 + distance));
}
goblins = selection(goblins, threat);
int missile = 0;
for(int i = 0; i < goblins.size(); i++)
{
double damage = goblins.get(i).getHealth();
while(damage > 0 && missile < numOfMissiles)
{
targets[missile] = goblins.get(i);
damage -= algorDamage;
missile++;
}
}
/*for(int i = 0; i < numOfMissiles; i++)
{
int target = 0;
int j = 0;
boolean found = false;
while(j < goblins.size() && !found)
{
if(plannedDamage[j] < goblins.get(j).getHealth())
{
target = j;
found = true;
}
j++;
}
targets[i] = goblins.get(target);
plannedDamage[target] += algorDamage;
}*/
if(goblins.size() == 0)
{
//there are no goblins to shoot at. This is more of a failsafe.
targets = new Goblin[0];
}
return targets;
}

public static ArrayList<Goblin> selection(ArrayList<Goblin> arr, double[] threat)
{
int max = 0;
for(int i = 0; i < arr.size() - 1; i++)
{
max = i;
for(int j = i + 1; j < arr.size(); j++)
{
if(threat[j] > threat[max])
{
max = j;
}
}
Goblin temp = arr.get(i);
arr.set(i, arr.get(max));
arr.set(max, temp);

double temp2 = threat[i];
threat[i] = threat[max];
threat[max] = temp2;
}
return arr;
}

public static String[] selectionUp(String[] arr, int[] threat, int[] costs)
{
int max = 0;
for(int i = 0; i < arr.length - 1; i++)
{
max = i;
for(int j = i + 1; j < arr.length; j++)
{
if(threat[j] > threat[max])
{
max = j;
}
}
String temp = arr[i];
arr[i] = arr[max];
arr[max] = temp;

int temp2 = threat[i];
threat[i] = threat[max];
threat[max] = temp2;

int temp3 = costs[i];
costs[i] = costs[max];
costs[max] = temp3;
}
return arr;
}

public static ArrayList<String> upgradeChoice(Wizard wizard)
{
//These might be useful.
String[] upgradeNames = wizard.getUpgradeNames();
int[] upgradeCosts = wizard.getCosts();
int coins = wizard.getCoins();
double health = wizard.getHealth();
double[] values = wizard.getUpgradeValues();
/* These are the upgrades you can send back.
0 numOfMissiles,
1 missileCooldown,
2 missileDamage,
3 freezeTime,
4 health,
5 maxHealth,
6 purchaseOrb
7 wait}
*/
ArrayList<String> upgradeList = new ArrayList<>();
//heal each round.
int remaining = coins;
int[] priority = new int[upgradeNames.length];
for(int i = 0; i < upgradeNames.length; i++)
{
if(wizard.getHealth() <= 1)
{
priority[4] = 50;
}
else
{
priority[4] = 23;
}
if(wizard.getMaxHealth() <= 6)
{
priority[5] = 109;
}
else
{
priority[5] = 50;
}
priority[0] = 42; // amount of missiles
priority[2] = 213; // damage
priority[6] = 173; // orb
priority[1] = 164; // missile cd
priority[3] = 97; // freeze
}
upgradeNames = selectionUp(upgradeNames, priority, upgradeCosts);

for(int i = 0; i < upgradeNames.length; i++)
{
if(remaining >= upgradeCosts[i])
{
upgradeList.add(upgradeNames[i]);
remaining -= upgradeCosts[i];
}
}

//Remember that "coins" is not being changed herewhen you add an upgrade to your list.
// Think of this as a shopping list. As you put upgrades in your "cart", the amount
// of money in your pocket doesn't change. You have to do that calculation yourself.


//If no upgrades were purchased, we should wait.
if(upgradeList.size() == 0)
upgradeList.add("wait");
return upgradeList;
}
}