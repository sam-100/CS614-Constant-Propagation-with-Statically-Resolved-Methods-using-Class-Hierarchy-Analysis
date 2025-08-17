package visitor;

import java.util.*;
import syntaxtree.*;

public class BBVisitor {

    Set<BB> visited;
    boolean changed;
    Map<String, String> curr;

    public BBVisitor() {
        visited = new HashSet<BB>();
        changed = false;
        curr = new HashMap<String, String>();
    }
    
    public void visit(BB bb) {
        // 1. Calculate the in set from inEdges
        for(BB inBB : bb.incomingEdges)
        {
            curr = meet(curr, inBB.out);
        }
        bb.in = curr;

        // 2. Perform the IDFA on current basic block, and propogate constants from In to Out.
        for(int i=0; i<bb.instructions.size(); i++)
        {
            processInstruction(bb.instructions.get(i).instructionNode);
            if(!curr.equals(bb.outInstruction.get(i)))
            {
                changed = true;
                bb.outInstruction.set(i, new HashMap<String, String>(curr));
            }
        }
        
        // 3. Update the outSet of current BB
        bb.out = curr;


        // 4. Visit children basic blocks
        for(BB outBB : bb.outgoingEdges)
            outBB.accept(this);
    }


/* processInstruction methods for different types of instructions */
    void processInstruction(Node n) {
        if(n == null)
            return;

        if(n instanceof VarDeclaration)
        {
            VarDeclaration vd = (VarDeclaration)n;
            if(vd.f0.f0.which != 2)
                return;

            String variable = new String(vd.f1.f0.tokenImage);
            curr.put(variable, "TOP");
            return;
        }
        if(n instanceof AssignmentStatement)
        {
            AssignmentStatement assignment = (AssignmentStatement)n;
            if(!curr.containsKey(assignment.f0.f0.tokenImage))                    // rule out non-integer expressions
                return;
            
            String key = assignment.f0.f0.tokenImage;
            String value = evalExpression(assignment.f2);
            if(isInteger(value))
                curr.put(key, value);
            else
                curr.put(key, "BOTTOM");
            return;
        }
        
    }
    
    String evalExpression(Expression n) {
        switch(n.f0.which)
        {
            case 11:
                return evalExpression((PrimaryExpression)n.f0.choice);
            case 4:
                return evalExpression((PlusExpression)n.f0.choice);
            case 5:
                return evalExpression((MinusExpression)n.f0.choice);
            case 6:
                return evalExpression((TimesExpression)n.f0.choice);
            case 7:
                return evalExpression((DivExpression)n.f0.choice);
            default:
                return null;
        }
    }

    String evalExpression(PrimaryExpression pe) {
        if(pe.f0.which == 0)        // IntegerLiteral
        {
            IntegerLiteral il = (IntegerLiteral)pe.f0.choice;
            return il.f0.tokenImage;
        }
        if(pe.f0.which == 3)
        {
            String key = ((Identifier)pe.f0.choice).f0.tokenImage;
            return curr.get(key);
        }
        return null;
    }

    String evalExpression(PlusExpression pe) {
        String op1, op2;
        op1 = pe.f0.f0.tokenImage;
        op2 = pe.f2.f0.tokenImage;
        
        String val1, val2;
        val1 = curr.get(op1);
        val2 = curr.get(op2);

        if(isInteger(val1) && isInteger(val2))
            return String.valueOf(Integer.parseInt(val1) + Integer.parseInt(val2));
        if(val1.equals("TOP") && val2.equals("TOP"))
            return "TOP";
        return "BOTTOM";
    }

    String evalExpression(MinusExpression me) {
        String op1, op2;
        op1 = me.f0.f0.tokenImage;
        op2 = me.f2.f0.tokenImage;
        
        String val1, val2;
        val1 = curr.get(op1);
        val2 = curr.get(op2);

        if(isInteger(val1) && isInteger(val2))
            return String.valueOf(Integer.parseInt(val1) - Integer.parseInt(val2));
        if(val1.equals("TOP") && val2.equals("TOP"))
            return "TOP";
        return "BOTTOM";
    }

    String evalExpression(TimesExpression te) {
        String op1, op2;
        op1 = te.f0.f0.tokenImage;
        op2 = te.f2.f0.tokenImage;
        
        String val1, val2;
        val1 = curr.get(op1);
        val2 = curr.get(op2);

        if(isInteger(val1) && isInteger(val2))
            return String.valueOf(Integer.parseInt(val1) * Integer.parseInt(val2));
        if(val1.equals("TOP") && val2.equals("TOP"))
            return "TOP";
        return "BOTTOM";
    }

    String evalExpression(DivExpression de) {
        String op1, op2;
        op1 = de.f0.f0.tokenImage;
        op2 = de.f2.f0.tokenImage;
        
        String val1, val2;
        val1 = curr.get(op1);
        val2 = curr.get(op2);

        if(isInteger(val1) && isInteger(val2))
            return String.valueOf(Integer.parseInt(val1) / Integer.parseInt(val2));
        if(val1.equals("TOP") && val2.equals("TOP"))
            return "TOP";
        return "BOTTOM";
    }


/* Utility helper methods */

    public Map<String, String> meet(Map<String, String> first, Map<String, String> second) {
        Map<String, String> result = new HashMap<String, String>();
        for(Map.Entry<String, String> entry : first.entrySet())
        {
            String key, value;
            key = entry.getKey();
            value = entry.getValue();


            if(!result.containsKey(key))
                result.put(key, value);
            else
                result.put(key, meet(result.get(key), value));
        }

        for(Map.Entry<String, String> entry : second.entrySet())
        {
            String key, value;
            key = entry.getKey();
            value = entry.getValue();


            if(!result.containsKey(key))
                result.put(key, value);
            else
                result.put(key, meet(result.get(key), value));
        }

        return result;
    }

    String meet(String str1, String str2) {
        if(str1.equals("TOP"))
            return str2;
        if(str2.equals("TOP"))
            return str1;
        if(str1.equals("BOTTOM") || str2.equals("BOTTOM"))
            return "BOTTOM";
        if(str1.equals(str2))
            return str1;
        return "BOTTOM";
    }


    boolean isInteger(String str) {
        if(str == null)
            return false;
        try
        {
            Integer.parseInt(str);
        }
        catch(NumberFormatException exp)
        {
            return false;
        }
        return true;
    }

    // void processInstruction(AssignmentStatement n) {
    //     Expression exprn = n.f2;
    //     NodeChoice nc = (NodeChoice)exprn.f0;
        
        
    // }

    
    
    // Expression evalExpression(Node n) {
    //     // todo: evaluate and return the appropriate expression
    //     NodeChoice nc = (NodeChoice)n;
    //     switch(nc.which)
    //     {
    //         case 4:
    //             evalExpression
    //     }
    // }
}
