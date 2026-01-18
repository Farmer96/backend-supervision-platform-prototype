package io.boot.fast.common.utils.verify;

public class verify {

    public static boolean verifyText(String code,String text)
    {
        boolean flag = false;
        do
        {
            if(code.isEmpty() || text.isEmpty()) break;
            if(code.length() >= text.length()) break;
            int length = text.length();
            for(int i=0;i<length;i++)
            {
                Integer index = text.indexOf(code,i);
                if(index > 0) 
                {
                    flag = true; break;
                }
            }
        }while(false);
        return flag;
    }
}
