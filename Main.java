import syntaxtree.*;
import visitor.*;

import java.util.*;

public class Main {
   public static void main(String [] args) {
      try {

         Node root = new a2java(System.in).Goal();             // create the syntax tree referenced by the 'root'
         CFGGen cfgGen = new CFGGen();                         
         root.accept(cfgGen);                                  // Create a CFG from our syntax-tree
         ProgramCFG programCFG = cfgGen.getCFG();

         
         
      //    // Printing the DOT file
      //    BB.printBBDOT(programCFG);
         
      //    // For iterating over the program
      //    for (String className : programCFG.classMethodList.keySet()) {
      //       System.out.println("className: "+className);
      //       Set<String> methodList = programCFG.classMethodList.get(className);
      //       System.out.println("Class: " + className);
      //       for (String methodName : methodList) {
      //          System.out.println("Method: " + methodName);
      //          BB currentMethodBB = programCFG.methodBBSet.get(methodName);
      //          BB.printBB(currentMethodBB);
      //       }
      //   }

         // Assignment Starts here
         // You can write your own custom visitor(s)

         /* Plan for now:- 
          *    1. Write a visitor to the programCFG to traverse it, perfrom IDFA, and modify the nodes with the propogated constants.
          *    2. Write another visitor to traverse the program syntax tree and print the program.
         */
         
         // Create and pass a visitor to 'programCFG' to perform the constant propogation
         BBVisitor bbv = new BBVisitor();
         programCFG.accept(bbv);

         // Printing the program using a print visitor
         PrintVisitor pv = new PrintVisitor();
         root.accept(pv);
         
      }
      catch (ParseException e) {
         System.out.println(e.toString());
      }
   }
}
