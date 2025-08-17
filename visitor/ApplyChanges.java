package visitor;

import java.util.*;
import syntaxtree.*;

public class ApplyChanges {

    Set<BB> visited;
    Map<String, String> curr;

    public ApplyChanges() {
        visited = new HashSet<BB>();
        curr = new HashMap<String, String>();
    }
    
    public void visit(BB bb) {
        // 1. Update the instructions
        for(int i=1; i<bb.instructions.size(); i++)
        {
            curr = bb.outInstruction.get(i);

            processInstruction(bb.instructions.get(i).instructionNode);
            
        }

        // 2. Visit children basic blocks
        for(BB outBB : bb.outgoingEdges)
            outBB.accept(this);
    }


/* processInstruction methods for different types of instructions */
    void processInstruction(Node n) {
        if(n == null)
            return;

        if(n instanceof AssignmentStatement)
        {
            AssignmentStatement assignment = (AssignmentStatement)n;
            evalExpression(assignment.f2);                                        // evaluates and updates the expression
            return;
        }
        if(n instanceof ArrayAssignmentStatement)
        {
            ArrayAssignmentStatement arr_stmt = (ArrayAssignmentStatement)n;
            String key = arr_stmt.f2.f0.tokenImage;
            if(curr.containsKey(key) && isInteger(curr.get(key)))
                arr_stmt.f2.f0.tokenImage = curr.get(key);
        }
        if(n instanceof PrintStatement)
        {
            PrintStatement ps = (PrintStatement)n;
            String key = ps.f2.f0.tokenImage;
            if(curr.containsKey(key) && isInteger(curr.get(key)))
                ps.f2.f0.tokenImage = curr.get(key);
        }
        if(n instanceof MethodDeclaration)
        {
            MethodDeclaration md = (MethodDeclaration)n;
            String key = md.f10.f0.tokenImage;
            if(!isInteger(key) && curr.containsKey(key) && isInteger(curr.get(key)))
                md.f10.f0.tokenImage = curr.get(key);
        }
    }
    
    void evalExpression(Expression n) {
        switch(n.f0.which)
        {
            case 8:
                evalExpression((ArrayLookup)n.f0.choice);
                break;
            case 10:
                evalExpression((MessageSend)n.f0.choice);
                break;
            case 11:
                {
                    PrimaryExpression pe = (PrimaryExpression)n.f0.choice;
                    if(pe.f0.which == 3)
                    {
                        Identifier id = (Identifier)pe.f0.choice;
                        String key = id.f0.tokenImage;
                        if(isInteger(key) || !curr.containsKey(key))
                            return;
                        
                        String value = curr.get(key);
                        if(isInteger(value))
                            id.f0.tokenImage = value;
                    }
                }
                break;
            case 4:
                n.f0 = evalExpression((PlusExpression)n.f0.choice);
                break;
            case 5:
                n.f0 = evalExpression((MinusExpression)n.f0.choice);
                break;
            case 6:
                n.f0 = evalExpression((TimesExpression)n.f0.choice);
                break;
            case 7:
                n.f0 = evalExpression((DivExpression)n.f0.choice);
                break;
            
        }
    }

    void evalExpression(MessageSend ms) {
        
    }

    void evalExpression(ArrayLookup al) {
        System.out.println("Array Lookup: ");
        al.accept(new PrintVisitor<>());
        if(curr.containsKey(al.f2.f0.tokenImage) && isInteger(curr.get(al.f2.f0.tokenImage)))
            al.f2.f0.tokenImage = curr.get(al.f2.f0.tokenImage);
    }

    NodeChoice evalExpression(PrimaryExpression pr) {
        return null;
    }

    NodeChoice evalExpression(PlusExpression pe) {
        NodeChoice nc = new NodeChoice(pe, 4);
        NodeToken op1, op2;
        op1 = pe.f0.f0;
        op2 = pe.f2.f0;
        
        // constant propogation
        if(curr.containsKey(op1.tokenImage) && isInteger(curr.get(op1.tokenImage)))
            op1.tokenImage = curr.get(op1.tokenImage);
        if(curr.containsKey(op2.tokenImage) && isInteger(curr.get(op2.tokenImage)))
            op2.tokenImage = curr.get(op2.tokenImage);


        // Constant folding
        if(isInteger(op1.tokenImage) && isInteger(op2.tokenImage))
        {
            int val1, val2;
            val1 = Integer.parseInt(op1.tokenImage);
            val2 = Integer.parseInt(op2.tokenImage);
            String value = String.valueOf(val1+val2);
            nc.which = 11;
            nc.choice = new PrimaryExpression(new NodeChoice(new IntegerLiteral(new NodeToken(value)), 0));
            return nc;
        }
        
        
        return nc;
    }

    NodeChoice evalExpression(MinusExpression me) {
        NodeChoice nc = new NodeChoice(me, 5);
        NodeToken op1, op2;
        op1 = me.f0.f0;
        op2 = me.f2.f0;
        
        // Constant folding
        if(isInteger(op1.tokenImage) && isInteger(op2.tokenImage))
        {
            int val1, val2;
            val1 = Integer.parseInt(op1.tokenImage);
            val2 = Integer.parseInt(op2.tokenImage);
            String value = String.valueOf(val1-val2);
            nc.which = 11;
            nc.choice = new PrimaryExpression(new NodeChoice(new IntegerLiteral(new NodeToken(value)), 0));
            return nc;
        }

        // constant propogation
        if(curr.containsKey(op1.tokenImage) && isInteger(curr.get(op1.tokenImage)))
            op1.tokenImage = curr.get(op1.tokenImage);
        if(curr.containsKey(op2.tokenImage) && isInteger(curr.get(op2.tokenImage)))
            op2.tokenImage = curr.get(op2.tokenImage);
        
        return nc;
    }

    NodeChoice evalExpression(TimesExpression te) {
        NodeChoice nc = new NodeChoice(te, 6);
        NodeToken op1, op2;
        op1 = te.f0.f0;
        op2 = te.f2.f0;
        
        // Constant folding
        if(isInteger(op1.tokenImage) && isInteger(op2.tokenImage))
        {
            int val1, val2;
            val1 = Integer.parseInt(op1.tokenImage);
            val2 = Integer.parseInt(op2.tokenImage);
            String value = String.valueOf(val1*val2);
            nc.which = 11;
            nc.choice = new PrimaryExpression(new NodeChoice(new IntegerLiteral(new NodeToken(value)), 0));
            return nc;
        }

        // constant propogation
        if(curr.containsKey(op1.tokenImage) && isInteger(curr.get(op1.tokenImage)))
            op1.tokenImage = curr.get(op1.tokenImage);
        if(curr.containsKey(op2.tokenImage) && isInteger(curr.get(op2.tokenImage)))
            op2.tokenImage = curr.get(op2.tokenImage);
        
        return nc;
    }

    NodeChoice evalExpression(DivExpression de) {
        NodeChoice nc = new NodeChoice(de, 7);
        NodeToken op1, op2;
        op1 = de.f0.f0;
        op2 = de.f2.f0;
        
        // Constant folding
        if(isInteger(op1.tokenImage) && isInteger(op2.tokenImage))
        {
            int val1, val2;
            val1 = Integer.parseInt(op1.tokenImage);
            val2 = Integer.parseInt(op2.tokenImage);
            String value = String.valueOf(val1/val2);
            nc.which = 11;
            nc.choice = new PrimaryExpression(new NodeChoice(new IntegerLiteral(new NodeToken(value)), 0));
            return nc;
        }

        // constant propogation
        if(curr.containsKey(op1.tokenImage) && isInteger(curr.get(op1.tokenImage)))
            op1.tokenImage = curr.get(op1.tokenImage);
        if(curr.containsKey(op2.tokenImage) && isInteger(curr.get(op2.tokenImage)))
            op2.tokenImage = curr.get(op2.tokenImage);
        
        return nc;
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
