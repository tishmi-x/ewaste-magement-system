-- =====================================================
-- Sample data. Run AFTER 01_create_tables.sql (Run Script, F5)
-- =====================================================

INSERT INTO REQUESTER (Requester_ID, Name, Email, Requester_Type, Street, City, State) VALUES (1, 'Arun Kumar',        'arun@example.com',   'Individual',     '12 Gandhi Road', 'Vellore', 'Tamil Nadu');
INSERT INTO REQUESTER (Requester_ID, Name, Email, Requester_Type, Street, City, State) VALUES (2, 'TechNova Pvt Ltd',  'admin@technova.com', 'Bulk Generator', '45 IT Park',     'Chennai', 'Tamil Nadu');
INSERT INTO REQUESTER (Requester_ID, Name, Email, Requester_Type, Street, City, State) VALUES (3, 'Meena Iyer',        'meena@example.com',  'Individual',     '7 Lake View',    'Madurai', 'Tamil Nadu');
INSERT INTO REQUESTER (Requester_ID, Name, Email, Requester_Type, Street, City, State) VALUES (4, 'GreenOffice Corp',  'info@greenoffice.in','Bulk Generator', '9 Anna Salai',   'Chennai', 'Tamil Nadu');

INSERT INTO REQUESTER_PHONE VALUES (1, '9876500001');
INSERT INTO REQUESTER_PHONE VALUES (1, '9876500011');
INSERT INTO REQUESTER_PHONE VALUES (2, '9876500002');
INSERT INTO REQUESTER_PHONE VALUES (3, '9876500003');
INSERT INTO REQUESTER_PHONE VALUES (4, '9876500004');

INSERT INTO COLLECTION_CENTRE (Centre_ID, Street, City, State, Capacity) VALUES (1, '1 Eco Street',    'Vellore', 'Tamil Nadu', 500);
INSERT INTO COLLECTION_CENTRE (Centre_ID, Street, City, State, Capacity) VALUES (2, '22 Green Avenue', 'Chennai', 'Tamil Nadu', 2000);
INSERT INTO COLLECTION_CENTRE (Centre_ID, Street, City, State, Capacity) VALUES (3, '5 Recycle Lane',  'Madurai', 'Tamil Nadu', 800);

INSERT INTO CENTRE_PHONE VALUES (1, '04162000001');
INSERT INTO CENTRE_PHONE VALUES (2, '04442000002');
INSERT INTO CENTRE_PHONE VALUES (2, '04442000012');
INSERT INTO CENTRE_PHONE VALUES (3, '04522000003');

INSERT INTO RECYCLER (Recycler_ID, Name, Licence_No, Street, City, State) VALUES (1, 'EcoCycle Industries', 'TN-REC-1001', '10 Industrial Estate', 'Chennai',    'Tamil Nadu');
INSERT INTO RECYCLER (Recycler_ID, Name, Licence_No, Street, City, State) VALUES (2, 'MetalRenew Ltd',     'TN-REC-1002', '3 SIPCOT Park',        'Hosur',      'Tamil Nadu');
INSERT INTO RECYCLER (Recycler_ID, Name, Licence_No, Street, City, State) VALUES (3, 'GreenLoop Recyclers','TN-REC-1003', '8 Mill Road',           'Coimbatore', 'Tamil Nadu');

INSERT INTO RECYCLER_PHONE VALUES (1, '9444000001');
INSERT INTO RECYCLER_PHONE VALUES (2, '9444000002');
INSERT INTO RECYCLER_PHONE VALUES (3, '9444000003');
INSERT INTO RECYCLER_PHONE VALUES (3, '9444000013');

INSERT INTO PICKUP_REQUEST (Request_ID, Request_Date, Pickup_Date, Status, Remarks, Requester_ID) VALUES (1, DATE '2026-09-01', DATE '2026-09-03', 'Completed', 'Home pickup',        1);
INSERT INTO PICKUP_REQUEST (Request_ID, Request_Date, Pickup_Date, Status, Remarks, Requester_ID) VALUES (2, DATE '2026-09-05', DATE '2026-09-08', 'Completed', 'Bulk office clearance', 2);
INSERT INTO PICKUP_REQUEST (Request_ID, Request_Date, Pickup_Date, Status, Remarks, Requester_ID) VALUES (3, DATE '2026-09-12', DATE '2026-09-14', 'Picked Up', 'Old fridge',         3);
INSERT INTO PICKUP_REQUEST (Request_ID, Request_Date, Pickup_Date, Status, Remarks, Requester_ID) VALUES (4, DATE '2026-10-02', NULL,               'Requested', 'Printers',           4);

INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (1, 1, 'Laptop',              'Computer',  'Medium', 1,  2.5, 'Repairable', 1);
INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (1, 2, 'Mobile Phone',        'Mobile',    'Low',    2,  0.4, 'Scrap',      1);
INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (2, 1, 'Desktop Computers',   'Computer',  'Medium', 10, 80,  'Working',    2);
INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (2, 2, 'Lead Acid Batteries', 'Battery',   'High',   6,  48,  'Scrap',      2);
INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (3, 1, 'Refrigerator',        'Appliance', 'Medium', 1,  45,  'Scrap',      1);
INSERT INTO ITEM (Request_ID, Item_No, Name, Category, Hazard_Level, Quantity, Weight, Item_Condition, Centre_ID) VALUES (4, 1, 'Printers',            'Computer',  'Low',    5,  35,  'Repairable', 3);

INSERT INTO RECYCLED_MATERIAL (Material_ID, Name, Quantity, Weight, Recycler_ID) VALUES (1, 'Copper', 3, 12.5, 1);
INSERT INTO RECYCLED_MATERIAL (Material_ID, Name, Quantity, Weight, Recycler_ID) VALUES (2, 'Lead',   6, 30,   2);
INSERT INTO RECYCLED_MATERIAL (Material_ID, Name, Quantity, Weight, Recycler_ID) VALUES (3, 'Plastic',4, 25,   1);
INSERT INTO RECYCLED_MATERIAL (Material_ID, Name, Quantity, Weight, Recycler_ID) VALUES (4, 'Steel',  2, 40,   3);

INSERT INTO YIELDS VALUES (1, 1, 3);
INSERT INTO YIELDS VALUES (1, 2, 1);
INSERT INTO YIELDS VALUES (2, 1, 3);
INSERT INTO YIELDS VALUES (2, 2, 2);
INSERT INTO YIELDS VALUES (3, 1, 4);
INSERT INTO YIELDS VALUES (4, 1, 4);

INSERT INTO ASSIGNS VALUES (1, 1);
INSERT INTO ASSIGNS VALUES (1, 3);
INSERT INTO ASSIGNS VALUES (2, 1);
INSERT INTO ASSIGNS VALUES (2, 2);
INSERT INTO ASSIGNS VALUES (3, 3);

INSERT INTO CERTIFICATE (Certificate_No, Issue_Date, Valid_Upto, Material_ID) VALUES (1, DATE '2026-09-20', DATE '2027-09-20', 1);
INSERT INTO CERTIFICATE (Certificate_No, Issue_Date, Valid_Upto, Material_ID) VALUES (2, DATE '2026-09-22', DATE '2027-09-22', 2);
INSERT INTO CERTIFICATE (Certificate_No, Issue_Date, Valid_Upto, Material_ID) VALUES (3, DATE '2026-09-25', DATE '2027-09-25', 4);

COMMIT;

-- Check: item values (Estimated_Value is computed automatically)
SELECT Request_ID, Item_No, Name, Weight, Item_Condition, Estimated_Value FROM ITEM ORDER BY 1, 2;
